# Spring Boot + jOOQ Sample (`boot-jooq-spring-sample`)

A Spring Boot sample application demonstrating type-safe SQL querying and CRUD operations using **jOOQ**, **Liquibase** schema migrations, **OpenAPI/Swagger**, and **Testcontainers** integration tests.

---

## Features

- Type-safe SQL data access using jOOQ DAOs (`AuthorDAO`, `BookDAO`)
- One-to-many relationship queries (`authors` and `books`)
- Schema migrations managed with Liquibase (`db/changelog/db.changelog-master.yaml`)
- Bean Validation (`@Valid`) and centralized error handling (`GlobalExceptionHandler`)
- API documentation via SpringDoc OpenAPI / Swagger UI (`SwaggerConfig`)
- DAO unit/slice tests and full controller integration tests with Testcontainers (`AbstractIntegrationTest`, `SQLContainerConfig`)

---

## REST API Endpoints

### Authors (`/api/authors`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/authors?offset=0&limit=10` | List authors (paginated, ordered by ID ascending) |
| `GET` | `/api/authors/{id}` | Get an author by ID (`404` if not found) |
| `GET` | `/api/authors/{id}/books` | Get an author along with their books (`404` if not found) |
| `POST` | `/api/authors` | Create a new author (`201 Created` with `Location` header; `409` on constraint violation) |
| `PUT` | `/api/authors/{id}` | Update an author's name and email (`404` if not found; `409` on constraint violation) |
| `DELETE` | `/api/authors/{id}` | Delete an author and their books (`204 No Content`) |

### Books (`/api/books`)

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/books` | List all books (ordered by ID ascending) |
| `GET` | `/api/books/{id}` | Get a book by ID (`404` if not found) |
| `GET` | `/api/books/by-author/{authorId}` | List books for a given author (`404` if author not found) |
| `POST` | `/api/books` | Create a new book (`201 Created` with `Location` header; `404` if author missing; `409` on constraint violation) |
| `DELETE` | `/api/books/{id}` | Delete a book (`204 No Content`) |

---

## Getting Started

### Prerequisites

- Java (as configured in `pom.xml`)
- Maven (or use the included `./mvnw` wrapper)
- Docker (for running Testcontainers-based tests / local database)

### Run Tests

```shell
./mvnw clean verify
```

### Run Locally

```shell
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Or run `TestJooqSpringApplication` from your IDE to start the application with Testcontainers.

### API Documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`
