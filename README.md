# Brickmart

REST API магазину цегли на Spring Boot: цегла (`/api/bricks`) і постачальники (`/api/suppliers`).
Дані зберігаються в PostgreSQL.

## Запуск

```bash
docker compose up -d   # PostgreSQL на порту 5433
./mvnw spring-boot:run
```

Тести: `./mvnw test` (потрібен Docker — Testcontainers сам піднімає Postgres).

## База даних

- `Brick` і `Supplier` — JPA-сутності (таблиці `bricks`, `suppliers`).
- Репозиторії працюють через Spring Data JPA, сервіси й контролери не змінювались.
- Стара in-memory реалізація лишилась під профілем `inmemory`.

Дані переживають перезапуск — після створення постачальника і рестарту:

```
$ docker exec brickmart-db psql -U brickmart -d brickmart -c "SELECT id, company_name, city FROM suppliers;"
 id | company_name |  city
----+--------------+---------
  1 | Керамейя     | Житомир
  ...
  6 | Будмайстер   | Одеса
```

## Що покрито тестами

- Сервіси — модульні тести з mock-репозиторієм.
- Контролери — `@WebMvcTest` + `MockMvc`: CRUD, `404`, `400`.
- Постачальники проти реального Postgres — Testcontainers: збереження, фільтр, оновлення, видалення.

## Формат помилки

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Постачальника з id=999 не знайдено",
  "details": []
}
```
