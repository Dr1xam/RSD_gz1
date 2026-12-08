# Brickmart

REST API магазину цегли на Spring Boot: цегла (`/api/bricks`), постачальники (`/api/suppliers`)
і відгуки на цеглу (`/api/bricks/{id}/reviews`).
Каталог зберігається в PostgreSQL, відгуки — у MongoDB.

## Запуск

```bash
docker compose up -d   # PostgreSQL на порту 5433, MongoDB на 27017
./mvnw spring-boot:run
```

Тести: `./mvnw test` (потрібен Docker — Testcontainers сам піднімає Postgres і Mongo).

## База даних

- `Brick` і `Supplier` — JPA-сутності (таблиці `bricks`, `suppliers`).
- Репозиторії працюють через Spring Data JPA, стара in-memory реалізація лишилась під профілем `inmemory`.

Дані переживають перезапуск — після створення постачальника і рестарту:

```
$ docker exec brickmart-db psql -U brickmart -d brickmart -c "SELECT id, company_name, city FROM suppliers;"
 id | company_name |  city
----+--------------+---------
  1 | Керамейя     | Житомир
  ...
  6 | Будмайстер   | Одеса
```

## Міграції (Liquibase)

Схему й початкові дані створює Liquibase, Hibernate лише перевіряє схему (`ddl-auto: validate`).

- `001-create-tables` — таблиці `bricks` і `suppliers`;
- `002-seed-data` — 20 цеглин і 5 постачальників;
- `003-more-bricks` — ще 3 цеглини;
- `004-more-suppliers` — ще 15 постачальників;
- `005-view-and-function` — view `suppliers_fast_delivery` і функція `count_bricks_by_type`;
- `006-brick-full-text-search` — стовпець `search_vector`, GIN-індекс і тригер для пошуку цеглин.

Застосовані changeSet'и записуються в таблицю `databasechangelog`, тому при перезапуску вони не виконуються вдруге.

**Що буде, якщо змінити вже застосований changeSet.** Liquibase зберігає контрольну суму кожного changeSet'а.
Я змінив ціну в `002-seed-data` і перезапустив застосунок — він не стартував:

```
Validation Failed:
     1 changesets check sum
          db/changelog/changes/002-seed-data.yaml::002-seed-bricks::Dr1xam
          was: 9:e5f961d9129122f3753f16f03ad19507 but is now: 9:051324bd05f1f21b7b386fed7e50e7e8
```

Так зроблено навмисно: зміна вже застосована до бази, і правка файлу її не скасує.
Застосовані changeSet'и не редагують — зміни додають новим changeSet'ом.

## Пагінація

`GET /api/bricks/page?page=0&size=2&sort=price,desc`

```json
{
  "content": [ ...2 цеглини... ],
  "page": 0,
  "size": 2,
  "totalElements": 23,
  "totalPages": 12
}
```

`page` рахується з 0, `size` за замовчуванням 20. Невідоме поле в `sort` — `400`.

- `GET /api/bricks/page?brickType=...` — фільтр через похідний метод `findByBrickTypeIgnoreCase(type, pageable)`;
- `GET /api/suppliers/page?specialization=...` — фільтр через `@Query` (параметр необов'язковий).

Фільтр за виробником — `GET /api/bricks/page?manufacturer=євро` (можна разом із `brickType`).
Це JPQL `@Query` з необов'язковими параметрами: `(:pattern IS NULL OR LOWER(b.manufacturer) LIKE CAST(:pattern AS string))`,
сам патерн `%євро%` будує адаптер.

## Повнотекстовий пошук

`GET /api/bricks/search?q=клінкерна цегла`

- у таблиці `bricks` є стовпець `search_vector` (`tsvector`) з назви, типу, виробника й опису;
  назва має найбільшу вагу, опис — найменшу;
- вектор перераховує тригер `BEFORE INSERT OR UPDATE`, по стовпцю є GIN-індекс;
- запит нативний: `search_vector @@ plainto_tsquery('simple', :q)`, сортування за `ts_rank`;
- конфігурація `simple` — без стемінгу, бо української конфігурації в PostgreSQL немає;
- шукаються цілі слова (`графі` нічого не знайде), кілька слів звужують результат;
- `search_vector` не замаплений у `Brick` — це суто колонка БД.

## Відгуки в MongoDB

| Метод | Шлях | Що робить |
|---|---|---|
| `GET` | `/api/bricks/{id}/reviews` | відгуки на цеглину, найновіші спершу (`404`, якщо цеглини немає) |
| `POST` | `/api/bricks/{id}/reviews` | додати відгук (`201`; `404` — цеглини немає; `400` — порожній текст або оцінка поза 1–5) |
| `POST` | `/api/reviews/{reviewId}/replies` | додати відповідь усередину відгуку (`201` / `404`) |
| `GET` | `/api/reviews?replyAuthor=...` | відгуки, де є відповідь цього автора (запит за вкладеним полем) |
| `DELETE` | `/api/reviews/{reviewId}` | видалити відгук (`204` / `404`) |

Документ `BrickReview` (`@Document("brick_reviews")`): `id` (`_id`, рядок), `brickId`, `author`, `rating`, `text`,
`tags` (масив), `createdAt` і вкладений масив `replies` (`author`, `text`, `createdAt`).
Репозиторій — `MongoRepository<BrickReview, String>` з похідними методами
`findByBrickIdOrderByCreatedAtDescIdDesc` і `findByRepliesAuthorOrderByCreatedAtDesc`.

**Чому відгуки в Mongo, а не в Postgres.**

- Відгук — самодостатній документ: текст, оцінка, теги і гілка відповідей читаються й показуються разом.
  У Mongo це один документ, у Postgres були б таблиці `reviews`, `review_tags`, `review_replies` і `JOIN`-и.
- Структура гнучка: в одних відгуків є теги, в інших ні, відповідей може бути від нуля до багатьох;
  нові поля (фото, «плюси/мінуси») можна додавати без міграції.
- Відгуки не беруть участі в транзакціях каталогу (ціни, постачальники) і їм не потрібні
  зв'язки з іншими таблицями, крім посилання на цеглину.
- Каталог навпаки — сувора схема, фільтри, пагінація, view, повнотекстовий пошук — тому лишається в Postgres.

**Узгодженість.** Між базами немає зовнішнього ключа: `brickId` — звичайне поле. Тому сервіс перед додаванням
(і переглядом) відгуків перевіряє, що цеглина існує в Postgres, інакше `404`.

## View і функція

- `GET /api/suppliers/fast-delivery` — сторінка з view `suppliers_fast_delivery` (доставка до 2 днів), нативний запит + `countQuery`.
- `GET /api/bricks/count?brickType=Шамотна` — виклик функції `count_bricks_by_type`, відповідь `{"brickType":"Шамотна","count":4}`.

## Що покрито тестами

- Сервіси — модульні тести з mock-репозиторієм.
- Контролери — `@WebMvcTest` + `MockMvc`: CRUD, `404`, `400`.
- Проти реального Postgres (Testcontainers): CRUD, пагінація (25 записів, `size=10`), фільтри, view і функція.
- Відгуки — інтеграційний тест проти Postgres і Mongo в контейнерах (MockMvc): додавання й перелік
  (найновіші спершу), `404` для неіснуючої цеглини, `400`, видалення, вкладені відповіді й пошук за ними,
  CRUD і похідний метод репозиторію. Колекція чиститься перед кожним тестом, порядок тестів випадковий.
- Репозиторій цеглин — `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = NONE)` проти Postgres у контейнері:
  пошук за словом (не підрядком), кілька слів, порядок за релевантністю, тригер при оновленні, пагінація, обидва фільтри.
  Тест сам прибирає стартовий сід і готує свої дані, транзакція відкочується після кожного тесту.
  Контейнер один на всі тести, перед кожним тестом таблиці очищаються, тож кожен тест створює свої дані.

## Формат помилки

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Постачальника з id=999 не знайдено",
  "details": []
}
```
