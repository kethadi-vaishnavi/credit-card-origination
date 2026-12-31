# Credit Card Application System

Full stack demo for the sanitized hackathon brief: React + Vite, Java 17, Spring Boot, Spring Data JPA/Hibernate, PostgreSQL, Bean Validation, BCrypt, and OpenAPI.

## Included flows

1. Submit a customer application with personal, employment, salary, existing-card, and identity information.
2. Use a supplied existing score when present; otherwise calculate a score with the rules below.
3. Approve a Platinum, Gold, or Visa card, or request additional documents.
4. Give the customer one-time card setup credentials and let them change the initial PIN after checking the initial PIN and identity document. Successful changes create an audit row that contains no PIN.

## Decisions for rules the brief leaves open

- If the identity document has a prior application, the latest stored score takes precedence over salary and card count; applicants cannot provide their own score.
- When calculating a new score, two or more existing cards takes precedence over salary.
- Exactly $50,000 and $200,000 are in the middle salary band (score 150). More than $200,000 earns 500; below $50,000 earns 50.
- Scores 500, 300, and 150 map to Platinum ($40,000), Gold ($20,000), and Visa ($10,000). Score 50 or an unlisted existing score requests additional documents and issues no card.
- Salaries are USD as stated by the brief.

## Run locally

Requirements: Java 17+, Maven, Node.js 18+, npm, and Docker Desktop.

Start PostgreSQL from this folder:

```sh
docker compose up -d postgres
```

Start the API in one terminal:

```sh
mvn spring-boot:run
```

Start the React app in another terminal:

```sh
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The API is at `http://localhost:8080`; OpenAPI UI is at `http://localhost:8080/swagger-ui.html`.

The database URL and credentials can be set with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Set `FRONTEND_ORIGIN` to change the allowed browser origin. Hibernate schema update is configured for local demo use.

## API

### `POST /api/applications`

```json
{
  "name": "Rahul Sharma",
  "email": "rahul@example.com",
  "phoneNumber": "+1 555 0100",
  "employmentType": "SALARIED",
  "annualSalary": 250000,
  "documentType": "PASSPORT",
  "documentNumber": "P123456",
  "existingCreditCards": 0
}
```

Returns `201 Created`. For an approved application, the response includes a masked card number and one-time `oneTimeCardNumber` and `initialPin` values. The PIN is BCrypt hashed before persistence; the plaintext PIN is never logged or included in audit data. The one-time fields are returned only by the issuance response because the brief expects the new customer to receive setup credentials. The UI displays them once; a production deployment should deliver them over an authenticated, protected channel.

For a score of 50 or an unrecognized existing score, the response status is `ADDITIONAL_DOCUMENTS_REQUIRED`, with no card credentials.

### `POST /api/cards/pin/change`

```json
{
  "cardNumber": "4111111111111111",
  "initialPin": "0123",
  "documentNumber": "P123456",
  "newPin": "9876",
  "confirmationPin": "9876"
}
```

Returns `200 OK` after matching the card, initial PIN, and identity document, hashing the new PIN, and saving a `PIN_CHANGED` audit entry. Invalid values return `400`; failed initial PIN or identity checks return `401`.

## Tests

```sh
mvn test
```

Unit tests cover existing-score precedence, card-count priority, salary boundaries, tier/limit allocation, additional-document decisions, and PIN change auditing.
abc
