# BalanceService

Сервис управления банковскими счетами: создание счёта, просмотр баланса, переводы между счетами.

## Требования

- **Java 17+**
- (Опционально) Docker — если запускаете БД отдельно

## Как запустить приложение

### Запуск через Gradle (встроенная H2 в памяти)

```bash
./gradlew bootRun
```

Приложение поднимется на порту **8080**. База H2 создаётся в памяти при старте (данные не сохраняются между перезапусками).

### Запуск тестов

```bash
./gradlew test
```

### Сборка JAR

```bash
./gradlew build
```

Запуск собранного JAR:

```bash
java -jar build/libs/BalanceService-*.jar
```

(Имя артефакта может отличаться — смотрите вывод `./gradlew build` или каталог `build/libs/`.)

## API

- **POST** `/accounts` — создание счёта. Тело: `{ "ownerName": "Имя владельца" }`. Ответ: `walletId`, `ownerName`, `balance`.
- **GET** `/accounts/{walletId}/balance` — получение баланса по номеру счёта.
- **POST** `/accounts/transfer` — перевод средств. Тело: `sourceWalletId`, `targetWalletId`, `amount`.

## Конфигурация

Основные настройки в `src/main/resources/application.yml`:

- `server.port` — порт HTTP (по умолчанию 8080).
- `app.repository.lock-timeout-ms` — таймаут пессимистической блокировки при переводах (мс).
