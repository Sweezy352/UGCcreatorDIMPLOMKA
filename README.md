# UGC Platform — Маркетплейс для блогеров и заказчиков

Это REST API приложение на Spring Boot для связи блогеров (UGC-креаторов) с заказчиками рекламы.

---

## Что умеет приложение

- Заказчики размещают рекламные кампании с требованиями к аудитории блогера
- Блогеры находят подходящие кампании и оставляют отклики
- Заказчики одобряют или отклоняют отклики
- Система автоматически проверяет: достаточно ли подписчиков у блогера для кампании

---

## Требования

Вам нужно установить только две программы:

### 1. Java 17

**Проверить, установлена ли Java:**
```bash
java -version
```
Если видите `java version "17..."` — всё готово.

**Если Java не установлена:**
- Перейдите на https://adoptium.net
- Скачайте **Temurin 17 (LTS)**
- Установите как обычную программу
- После установки снова выполните `java -version`

### 2. Maven (опционально)

В проекте уже есть встроенный Maven (`mvnw`), отдельная установка не нужна.

---

## Запуск приложения

### Шаг 1 — Скачайте проект

Если у вас есть архив — распакуйте его в любую папку.

### Шаг 2 — Откройте терминал в папке проекта

- **Windows:** откройте папку проекта, зажмите Shift и кликните правой кнопкой → "Открыть окно PowerShell здесь"
- **Mac/Linux:** откройте Terminal, перейдите в папку командой `cd путь/к/папке`

### Шаг 3 — Запустите приложение

**На Mac/Linux:**
```bash
./mvnw spring-boot:run
```

**На Windows:**
```bash
mvnw.cmd spring-boot:run
```

### Шаг 4 — Дождитесь запуска

Когда увидите в терминале строку:
```
Started UgCcreatorApplication in X.XXX seconds
```
— приложение готово к работе.

> Первый запуск может занять 2-5 минут — Maven скачивает зависимости из интернета.

---

## Как проверить что всё работает

Откройте браузер и перейдите по адресу:

| Что | Адрес |
|-----|-------|
| Swagger UI (документация API) | http://localhost:8080/swagger-ui.html |
| База данных H2 (веб-интерфейс) | http://localhost:8080/h2-console |
| Список всех блогеров | http://localhost:8080/api/bloggers |
| Список всех кампаний | http://localhost:8080/api/campaigns |

### Подключение к H2 Console

1. Откройте http://localhost:8080/h2-console
2. В поле **JDBC URL** введите: `jdbc:h2:mem:ugcdb`
3. **Username:** `sa`
4. **Password:** (оставьте пустым)
5. Нажмите **Connect**

---

## Примеры запросов через curl

> curl — это программа для отправки HTTP-запросов из терминала. На Mac/Linux она уже установлена. На Windows доступна в PowerShell.

### Создать заказчика
```bash
curl -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{
    "companyName": "Моя Компания",
    "email": "info@mycompany.ru",
    "description": "Описание нашей компании"
  }'
```

### Создать рекламную кампанию
```bash
curl -X POST http://localhost:8080/api/campaigns \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Реклама нашего продукта",
    "productDescription": "Описание продукта который нужно рекламировать",
    "requiredFollowers": 10000,
    "customerId": 1
  }'
```

### Создать блогера
```bash
curl -X POST http://localhost:8080/api/bloggers \
  -H "Content-Type: application/json" \
  -d '{
    "nickname": "myblogger",
    "platform": "YouTube",
    "followerCount": 50000,
    "bio": "Описание блогера"
  }'
```

### Найти кампании доступные блогеру с 50 000 подписчиков
```bash
curl "http://localhost:8080/api/campaigns?followerCount=50000"
```

### Оставить отклик на кампанию
```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Хочу рекламировать ваш продукт своей аудитории",
    "bloggerId": 1,
    "adCampaignId": 1
  }'
```

### Одобрить отклик
```bash
curl -X PUT "http://localhost:8080/api/applications/1?status=APPROVED"
```

### Получить все отклики на кампанию со статусом PENDING
```bash
curl "http://localhost:8080/api/applications?adCampaignId=1&status=PENDING"
```

### Получить список блогеров с сортировкой и пагинацией
```bash
curl "http://localhost:8080/api/bloggers?page=0&size=5&sort=followerCount,desc"
```

---

## Остановка приложения

В терминале где запущено приложение нажмите **Ctrl+C**.

---

## Структура проекта

```
src/main/java/com/example/ugccreator/
├── controller/     — REST эндпоинты (принимают HTTP запросы)
├── service/        — бизнес-логика
├── repository/     — работа с базой данных
├── dto/            — объекты для передачи данных
├── mapper/         — конвертация Entity ↔ DTO
└── entity/         — модели данных (таблицы БД)

src/main/resources/
├── db/migration/
│   ├── V1__init_schema.sql   — создание таблиц
│   └── V2__insert_data.sql   — тестовые данные
└── application.properties    — настройки приложения
```
