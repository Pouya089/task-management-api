# Task Management API

[![CI](https://github.com/Pouya089/task-management-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Pouya089/task-management-api/actions/workflows/ci.yml)

A REST API for managing users and their tasks, built with Java 21, Spring Boot and PostgreSQL.

## Features

- Create, read, update and delete users and tasks
- Pagination, sorting and filtering by status and priority
- Input validation and consistent JSON error responses (400, 404, 409)
- Unique email addresses, enforced in the service and in the database
- Interactive API documentation with Swagger UI

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1, Spring Data JPA |
| Database | PostgreSQL 17, Flyway |
| Testing | JUnit 5, Mockito, MockMvc, Testcontainers, JaCoCo |
| Documentation | OpenAPI, Swagger UI |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Getting Started

You only need Docker.

```bash
git clone https://github.com/Pouya089/task-management-api.git
cd task-management-api
docker compose up --build
```

Then open http://localhost:8080/swagger-ui/index.html

## API Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/users` | Create a user |
| GET | `/users` | Get all users |
| GET | `/users/{id}` | Get a user |
| PUT | `/users/{id}` | Update a user |
| DELETE | `/users/{id}` | Delete a user without tasks |
| GET | `/users/{userId}/tasks` | Get all tasks of a user |
| POST | `/tasks` | Create a task |
| GET | `/tasks` | Get tasks with pagination, sorting and filters |
| GET | `/tasks/{id}` | Get a task |
| PUT | `/tasks/{id}` | Update a task |
| DELETE | `/tasks/{id}` | Delete a task |

Example:

```
GET /tasks?status=TODO&sortBy=priority&direction=desc&page=0&size=10
```

Example error response:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Email already in use: max@example.com",
  "timestamp": "2026-12-28T12:00:00"
}
```

## Architecture

The application uses a layered architecture:

`Controller → Service → Repository → PostgreSQL`

DTOs separate the API from the database entities. Flyway manages the database schema with versioned SQL migrations.

## Testing

The project has 70 automated tests with 97% instruction and 100% branch coverage. Repository and API integration tests run against a real PostgreSQL database using Testcontainers.

```bash
./gradlew test
```

Running the tests requires Java 21 and Docker. The coverage report is created at `build/reports/jacoco/test/html/index.html`.