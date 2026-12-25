# Currency Exchange Office REST API

Учебный проект №3 ментора Сергея Жукова.
REST API валютного обменника на чистых Java Servlets + JDBC + PostgreSQL.

## Описание

Приложение реализует базовый функционал обменного пункта:
- управление списком валют (CRUD);
- управление обменными курсами (CRUD);
- расчёт суммы обмена между двумя валютами по трём сценариям
  (прямой курс / обратный курс / через USD).

## Технологии

- Java 17
- Jakarta Servlet API 6.1 (чистые Servlets, без фреймворков)
- JDBC + PostgreSQL 16
- Jackson 2.17 (сериализация в JSON)
- Maven 3 (сборка)
- Docker + Docker Compose (деплой)
- Тестовый фронтенд: [zhukovsd/currency-exchange-frontend](https://github.com/zhukovsd/currency-exchange-frontend)

## Архитектура

Слоистая архитектура:

servlet → service → dao → PostgreSQL

- **servlet** — парсинг HTTP-запроса, валидация, маппинг исключений на HTTP-коды.
- **service** — бизнес-логика (три сценария поиска курса, расчёт обмена).
- **dao** — SQL-запросы через JDBC, работа с `ConnectionManager`.
- **model** : `Currency`, `ExchangeRate`, `Exchange`.
- **exception** — кастомные исключения (`CurrencyNotFoundException`, `exchangeRatesNotFoundException` и т.д.).
- **util** — `ConnectionManager`, `ResponseUtils`, `StringUtil`.

## Эндпоинты

| Метод | Путь                            | Описание                               |
|-------|---------------------------------|----------------------------------------|
| GET   | `/currencies`                   | Список всех валют                      |
| GET   | `/currency/{код валюты}`        | Валюта по коду                         |
| POST  | `/currency`                     | Добавить новую валюту                  |
| GET   | `/exchangeRates`                | Все обменные курсы                     |
| GET   | `/exchangeRate/{валютная пара}` | Курс конкретной пары (например USDRUB) |
| POST  | `/exchangeRate`                 | Создать новый курс                     |
| PATCH | `/exchangeRate/{валютная пара}` | Обновить существующий курс             |
| GET   | `/exchange?from=&to=&amount=`   | Расчёт обмена                          |



Запуск локально


Шаг 1. Создать базу данных

Шаг 2. Инициализировать схему и данные

Шаг 3. Настроить подключение

В конфигурации запуска Tomcat (вкладка «Запуск/Подключение» → Environment variables) задать:

| Переменная  | Значение                                       |
|-------------|------------------------------------------------|
| DB_URL      | jdbc:postgresql://localhost:5432/"название БЗ" |
| DB_USER     | "логин"                                        |
| DB_PASSWORD | "пароль"                                       |

Шаг 4. Собрать и запустить

#### Запуск через Docker (рекомендуется)
Самый быстрый способ — одной командой поднимается и БД, и приложение:
```bash
mvn clean package
docker compose up -d
```
Остановить:
```bash
docker compose down
```

Тестирование:

## Postman 

### Примеры запросов

**Получить список валют:**

```bash
curl http://localhost:8080/currencies
```

Добавить валюту:
```bash
curl -X POST http://localhost:8080/currency \
  -d "code=JPY&fullName=Japanese Yen&sign=¥"
```
Рассчитать обмен 10 USD в RUB:
```bash
curl "http://localhost:8080/exchange?from=USD&to=RUB&amount=10"
```

## или  Тестовый фронтенд в браузере http://localhost:8080/