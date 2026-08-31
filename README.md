# TaskFlow API

[![ci](https://github.com/ElitonScos/taskflow-api/actions/workflows/ci.yml/badge.svg)](https://github.com/ElitonScos/taskflow-api/actions/workflows/ci.yml)

A Kanban board backend built with Java 21 and Spring Boot. JWT authentication,
task management with drag and drop friendly ordering, and avatar uploads.
Pairs with the [taskflow-web](https://github.com/ElitonScos/taskflow-web) frontend.

## Stack

Spring Boot 4, Spring Security with JWT, Spring Data JPA, PostgreSQL, Flyway
migrations, Bean Validation, JUnit 5 and Mockito for unit tests, MockMvc for
an end to end authentication flow test.

## Domain

Users register and log in to get a JWT. Tasks belong to a status column
(To Do, In Progress, Done) and carry a position used to order them within
the column, which is what a drag and drop frontend needs to persist a
reorder. A task can have an assignee, a priority and a due date.

## Running locally

With Docker, API and PostgreSQL together:

```
docker compose up --build
```

The API listens on port 8080.

Without Docker, using an embedded H2 database:

```
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Tests

```
./mvnw test
```

12 tests: authentication service, task service and a full register, login,
protected endpoint flow through MockMvc.

## API overview

```
POST   /api/auth/register
POST   /api/auth/login
GET    /api/users/me
GET    /api/users
POST   /api/users/me/avatar
GET    /api/tasks
POST   /api/tasks
PUT    /api/tasks/{id}
PATCH  /api/tasks/{id}/status
DELETE /api/tasks/{id}
```

Protected routes require an `Authorization: Bearer <token>` header, obtained
from the register or login response.

## License

MIT
