# Система управления банковскими картами

Backend-приложение на Java (Spring Boot) для управления банковскими картами с поддержкой аутентификации, переводов, управления статусами и ролевой авторизацией.

---

## Основные возможности

- **Аутентификация и авторизация** с использованием JWT
- **Роли**: `USER`, `ADMIN`
- **CRUD для банковских карт**
- **Переводы между своими картами**
- **Просмотр и фильтрация карт с пагинацией**
- **Шифрование и маскирование номеров карт**
- **Документация API** через Swagger UI / OpenAPI

---

## Технологии

- **Java 17+**
- **Spring Boot**
- **Spring Security**
- **Spring Data JPA**
- **PostgreSQL / MySQL**
- **Liquibase** (миграции БД)
- **JWT** (аутентификация)
- **Docker / Docker Compose**
- **Swagger UI / OpenAPI**
- **JUnit / Mockito** (тестирование)

---

## Запуск приложения

### Требования

- Java 17+
- Docker и Docker Compose
- Git

---

### Запуск через Docker Compose (рекомендуется)

1. **Клонируйте репозиторий**:

    ```bash:
    git clone https://github.com/DmitriyTumakov/bank-rest-main.git
    cd bank-rest-main
    ```

2. **Запустите приложение**:

   ```bash
      docker-compose up --build
   ```

> Приложение будет доступно по адресу: `http://localhost:8080`

---

### Запуск тестов

   ```bash
      ./mvnw test
   ```