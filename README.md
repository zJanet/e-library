# E-Library Service

A RESTful backend service for an e-library platform allowing users to browse, inspect, borrow, and return digital publications (books and journals).

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 4 (Spring Web, Spring Data JPA, Bean Validation)
- **Database:** H2 In-Memory Database (Zero-setup for local evaluation)
- **Build Tool:** Maven

---

## Quick Start

### Prerequisites
- JDK 17+
- Maven 3.8+ (or use the included `./mvnw` wrapper)

### Running the Application

```bash
./mvnw spring-boot:run
```

The server will start on `http://localhost:8080` (API base path: `/api/v1`, e.g., `http://localhost:8080/api/v1/publications`). On startup, `DataInitializer` automatically seeds sample books and journals into the database so the endpoints can be tested immediately.


### Running Tests

```bash
./mvnw test
```

---

## API Reference

All state-mutating and user-specific endpoints require an `X-User-Id` HTTP header to identify the caller.

| Method | Endpoint | Description | Required Headers / Query Params |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/publications` | Browse paginated books & journals | Optional query: `type` (`BOOK`/`JOURNAL`), `keyword`, `page`, `size`, `sort` |
| `GET` | `/api/v1/publications/{id}` | Retrieve detailed info of a publication | Path param: `id` |
| `POST` | `/api/v1/publications/{id}/borrow` | Borrow a copy of a publication | Header: `X-User-Id` |
| `POST` | `/api/v1/publications/{id}/return` | Return a currently borrowed copy | Header: `X-User-Id` |
| `GET` | `/api/v1/users/me/borrows` | View user's currently active borrows | Header: `X-User-Id` |

### Sample `curl` Workflow

**1. Browse available publications**
```bash
curl -X GET "http://localhost:8080/api/v1/publications?type=BOOK&keyword=Clean"
```

**2. Get publication details**
```bash
curl -X GET "http://localhost:8080/api/v1/publications/1"
```

**3. Borrow a publication**
```bash
curl -X POST "http://localhost:8080/api/v1/publications/1/borrow" \
  -H "X-User-Id: user-001"
```

**4. View currently borrowed items**
```bash
curl -X GET "http://localhost:8080/api/v1/users/me/borrows" \
  -H "X-User-Id: user-001"
```

**5. Return a publication**
```bash
curl -X POST "http://localhost:8080/api/v1/publications/1/return" \
  -H "X-User-Id: user-001"
```

---

## Reasonable Assumptions

Where requirements were left open-ended, the following domain assumptions were made:

1. **Licensed Digital Copies:** Although content is digital, licensing agreements restrict simultaneous access. Each `Publication` tracks `totalCopies` and `availableCopies`.
2. **Unified Content Model:** Both books and journals share core metadata and borrowing lifecycles, modeled under a unified `Publication` entity differentiated by `PublicationType` (`BOOK`, `JOURNAL`).
3. **Borrowing Rules:**
   - A user cannot hold multiple active borrows for the exact same publication simultaneously.
   - Default loan duration is **14 days** (`dueAt = borrowedAt + 14 days`).
   - Returning an item immediately restores `availableCopies` and transitions the `BorrowRecord` to `RETURNED`.
4. **Simplified User Context:** To keep scope focused on core domain logic rather than identity management, authentication is abstracted via the `X-User-Id` header.

---

## Architecture & Engineering Decisions

### 1. Layered Architecture & Rich Domain Model
- **Package Structure:** Organized cleanly by responsibility (`controller`, `service`, `repository`, `domain`, `dto`, `exception`, `config`).
- **Encapsulated Invariants:** State transitions (`borrowCopy()`, `returnCopy()`, `markReturned()`) live directly inside `Publication` and `BorrowRecord` rather than anemic getters/setters, guaranteeing domain invariants (e.g., preventing negative inventory).

### 2. Concurrency Control
- When multiple users attempt to borrow the last available copy concurrently, race conditions can cause over-borrowing.
- `PublicationRepository.findByIdWithLock` applies a **pessimistic write lock** (`LockModeType.PESSIMISTIC_WRITE`) within a `@Transactional` boundary to serialize inventory mutations safely.

### 3. API & DTO Separation
- Persistence entities are never exposed directly over HTTP.
- List endpoints return lightweight `PublicationSummaryResponse` projections, while detail endpoints return full `PublicationDetailResponse` payloads.

### 4. Consistent Error Handling
- `@RestControllerAdvice` (`GlobalExceptionHandler`) maps domain exceptions into structured JSON `ErrorResponse` payloads with semantic HTTP status codes (`404 Not Found`, `409 Conflict` for business rule violations, and `400 Bad Request` for invalid inputs).

---

## Trade-offs & Future Improvements

Given the 4–6 hour target scope, several deliberate trade-offs were made. In a production environment, the next iterations would include:

- **Authentication & Authorization:** Replace the `X-User-Id` header with Spring Security + OAuth2/JWT so user identity is cryptographically verified.
- **Persistent Storage & Migrations:** Swap H2 for PostgreSQL/MySQL and introduce Flyway or Liquibase for version-controlled schema migrations.
- **Holds / Waitlists & Overdue Handling:** Add a reservation queue when `availableCopies == 0` and a scheduled background job to flag overdue loans or auto-expire digital access upon `dueAt`.
- **Content Consumption Endpoint:** Add a `GET /api/v1/publications/{id}/content` endpoint that verifies an active `BORROWED` record before issuing a time-limited pre-signed URL (e.g., AWS S3) for reading/downloading.
