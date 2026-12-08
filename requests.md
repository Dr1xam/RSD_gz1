# Приклади запитів

```bash
# перелік цеглин
curl http://localhost:8080/api/bricks

# фільтр за типом
curl "http://localhost:8080/api/bricks?brickType=Керамічна"

# сторінка цеглин: 2 найдорожчі
curl "http://localhost:8080/api/bricks/page?size=2&sort=price,desc"

# дві різні сторінки (по 5, від найдешевших)
curl "http://localhost:8080/api/bricks/page?page=0&size=5&sort=price,asc"
# → Цегла силікатна пустотіла, Цегла рядова пустотіла М100, Цегла силікатна М200, ...  (totalPages: 5)
curl "http://localhost:8080/api/bricks/page?page=1&size=5&sort=price,asc"
# → Цегла керамічна М175, Цегла облицювальна пустотіла, Цегла облицювальна Солома, ...

# сторінка з фільтром за типом
curl "http://localhost:8080/api/bricks/page?brickType=Клінкерна&size=3&sort=price,desc"

# дві сторінки, від найдорожчих
curl "http://localhost:8080/api/bricks/page?page=0&size=5&sort=price,desc"
# → Цегла ручного формування, Клінкерна цегла тротуарна, Клінкерна цегла Антрацит, Клінкерна цегла Графіт, Цегла шамотна клиновидна  (totalElements: 23, totalPages: 5)
curl "http://localhost:8080/api/bricks/page?page=1&size=5&sort=price,desc"
# → Клінкерна цегла Пісок, Клінкерна цегла Червона, Цегла шамотна ША-8, Цегла шамотна ША-6, Цегла шамотна ША-5

# фільтр за виробником (@Query, частина назви без урахування регістру)
curl -G "http://localhost:8080/api/bricks/page" --data-urlencode "manufacturer=євро" -d size=5
# → 5 облицювальних цеглин Євротону
curl -G "http://localhost:8080/api/bricks/page" --data-urlencode "brickType=Керамічна" --data-urlencode "manufacturer=кера" -d sort=price,asc
# → Цегла рядова пустотіла М100, Цегла рядова повнотіла М150, Цегла керамічна М175

# повнотекстовий пошук (tsvector + ts_rank)
curl -G "http://localhost:8080/api/bricks/search" --data-urlencode "q=шамотна"
# → Цегла шамотна ША-8, Цегла шамотна ША-5, Цегла шамотна клиновидна, Цегла шамотна ША-6
curl -G "http://localhost:8080/api/bricks/search" --data-urlencode "q=клінкерна цегла"
# → 5 клінкерних цеглин (слово "цегла" саме по собі дає всі 23)
curl -G "http://localhost:8080/api/bricks/search" --data-urlencode "q=графіт"
# → Клінкерна цегла Графіт
curl -G "http://localhost:8080/api/bricks/search" --data-urlencode "q=графі"
# → []  (шукається слово, а не підрядок)

# без параметра q → 400
curl -i "http://localhost:8080/api/bricks/search"

# збережена функція count_bricks_by_type
curl "http://localhost:8080/api/bricks/count?brickType=Шамотна"
# → {"brickType":"Шамотна","count":4}

# одна цеглина з деталями
curl http://localhost:8080/api/bricks/1

# неіснуюча цеглина → 404
curl -i http://localhost:8080/api/bricks/999

# створити (201)
curl -i -X POST http://localhost:8080/api/bricks \
  -H "Content-Type: application/json" \
  -d '{"name":"Нова цеглина","manufacturer":"Виробник","price":12.00,"weight":3000,"brickType":"Керамічна","photoUrl":"/photos/x.jpg","description":"Опис"}'

# оновити (200 / 404)
curl -i -X PUT http://localhost:8080/api/bricks/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Оновлена","manufacturer":"Виробник","price":15.00,"weight":3000,"brickType":"Керамічна","photoUrl":"/photos/x.jpg","description":"Опис"}'

# видалити (204 / 404)
curl -i -X DELETE http://localhost:8080/api/bricks/2
```

## Постачальники

```bash
# перелік постачальників
curl http://localhost:8080/api/suppliers

# фільтр за спеціалізацією
curl "http://localhost:8080/api/suppliers?specialization=Керамічна"

# дві різні сторінки (по 5, за рейтингом)
curl "http://localhost:8080/api/suppliers/page?page=0&size=5&sort=rating,desc"
# → Клінкер Плюс, Старий Град, Карпатський Клінкер, Керамейя, ПічБуд  (totalElements: 20, totalPages: 4)
curl "http://localhost:8080/api/suppliers/page?page=1&size=5&sort=rating,desc"
# → Стоун Брік, Євротон, Дніпро-Кераміка, Черкаська Кераміка, Будмайстер

# сторінка з фільтром (@Query)
curl "http://localhost:8080/api/suppliers/page?specialization=Керамічна&size=3"

# SQL-view suppliers_fast_delivery (доставка до 2 днів)
curl "http://localhost:8080/api/suppliers/fast-delivery?page=0&size=4"
# → Євротон, Стоун Брік, Керамейя, Будмайстер  (totalElements: 7)

# один постачальник з деталями
curl http://localhost:8080/api/suppliers/1

# неіснуючий постачальник → 404
curl -i http://localhost:8080/api/suppliers/999

# створити (201)
curl -i -X POST http://localhost:8080/api/suppliers \
  -H "Content-Type: application/json" \
  -d '{"companyName":"Будмайстер","city":"Одеса","phone":"+380482000606","email":"sales@budmaister.ua","rating":4.3,"deliveryDays":2,"logoUrl":"/logos/budmaister.png","specialization":"Керамічна"}'

# оновити (200 / 404)
curl -i -X PUT http://localhost:8080/api/suppliers/1 \
  -H "Content-Type: application/json" \
  -d '{"companyName":"Керамейя Груп","city":"Житомир","phone":"+380412000101","email":"sales@kerameya.ua","rating":4.8,"deliveryDays":2,"logoUrl":"/logos/kerameya.png","specialization":"Керамічна"}'

# видалити (204 / 404)
curl -i -X DELETE http://localhost:8080/api/suppliers/2

# невалідний запит: порожня назва, рейтинг > 5, некоректний email → 400
curl -i -X POST http://localhost:8080/api/suppliers \
  -H "Content-Type: application/json" \
  -d '{"companyName":"","city":"Одеса","email":"not-an-email","rating":7,"deliveryDays":2,"specialization":"Керамічна"}'
```

## Відгуки (MongoDB)

```bash
# додати відгук (201)
curl -i -X POST http://localhost:8080/api/bricks/5/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":5,"text":"Тримає жар, для печі саме те","tags":["піч","жаростійка"]}'

curl -i -X POST http://localhost:8080/api/bricks/5/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Ірина","rating":4,"text":"Чи можна класти на звичайний розчин?"}'
# → {"id":"6b18fd02ae61d2d17dc0dc5b","brickId":5,"author":"Ірина",...,"replies":[]}

# перелік відгуків на цеглину — найновіші спершу
curl http://localhost:8080/api/bricks/5/reviews
# → [ {"author":"Ірина",...}, {"author":"Олег",...} ]

# відповідь на відгук — зберігається всередині документа
curl -i -X POST http://localhost:8080/api/reviews/6b18fd02ae61d2d17dc0dc5b/replies \
  -H "Content-Type: application/json" \
  -d '{"author":"Менеджер","text":"Ні, потрібен шамотний мертель"}'

# відгуки, де відповідав певний автор (запит за вкладеним полем)
curl -G http://localhost:8080/api/reviews --data-urlencode "replyAuthor=Менеджер"

# відгук на неіснуючу цеглину → 404
curl -i -X POST http://localhost:8080/api/bricks/999/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":5,"text":"Текст"}'
# → {"status":404,"error":"Not Found","message":"Цеглину з id=999 не знайдено","details":[]}

# порожній текст → 400
curl -i -X POST http://localhost:8080/api/bricks/5/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Олег","rating":5,"text":""}'
# → {"status":400,"error":"Bad Request","message":"Помилка валідації","details":["text: текст відгуку обов'язковий"]}

# видалити відгук (204 / 404)
curl -i -X DELETE http://localhost:8080/api/reviews/6b18fd02ae61d2d17dc0dc5b

# документи в самій базі
docker exec brickmart-mongo mongosh brickmart --eval 'db.brick_reviews.find().toArray()'
```
