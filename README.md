# Automated Credit Card Origination API

Spring Boot 3 / Java 17 REST API using PostgreSQL, Spring Data JPA, Jakarta Bean Validation, BCrypt, and springdoc OpenAPI.

## Run

Create a PostgreSQL database named `credit_origination` (or configure `DB_URL`) and set `DB_USERNAME` / `DB_PASSWORD` as needed, then run:

```sh
mvn spring-boot:run
```

OpenAPI UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI document: `http://localhost:8080/v3/api-docs`

Defaults are intended for local development. Use managed secrets and a migration tool such as Flyway for production; Hibernate schema update is enabled for convenient local setup.

## Endpoints

### `POST /api/applications`

```json
{"applicantName":"John Doe","email":"john@example.com","nationalId":"AB123456","annualIncome":90000,"creditScore":750}
```

Returns `201 Created` for both approved and rejected applications. Approved applications receive a virtual card. Card credentials are not included in API responses. Duplicate approved applications for a national ID return `409 Conflict`.

### `POST /api/cards/{cardId}/activate`

```json
{"pin":"1234"}
```

Returns `200 OK` after the PIN has been BCrypt hashed and stored. Invalid request data returns `400 Bad Request`.

## Tests

Run unit tests with `mvn test`.
