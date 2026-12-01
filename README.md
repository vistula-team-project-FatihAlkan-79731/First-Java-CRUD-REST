# First-Java-CRUD-REST – Book Catalog with a REST API

**First Java CRUD – REST API Extension**, Team Project – IT, Vistula University

| | |
|---|---|
| **Author** | Fatih Alkan |
| **Student ID** | 79731 |
| **Team partner** | Student ID 79879 (statistics endpoint) |
| **Repository** | https://github.com/vistula-team-project-FatihAlkan-79731/First-Java-CRUD-REST |
| **Based on** | [First-Java-CRUD-Fatih-Alkan-79731](https://github.com/vistula-team-project-FatihAlkan-79731/First-Java-CRUD-Fatih-Alkan-79731) (original repository was not changed) |

This project extends my first Java CRUD application (a book catalog with a Vaadin
user interface) with a **REST API**. The assignment allows another entity instead
of customers, so the API manages **books**. The Vaadin interface still works and
the REST API and the interface use **the same data** (same repository, same
H2 database): a book created through the API is visible in the table at once.

## Technologies

- Java 21, Spring Boot 4 (Spring Web MVC, Spring Data JPA, Bean Validation)
- Vaadin 25 (web user interface written in Java)
- H2 in-memory database (sample books are loaded at startup)
- springdoc-openapi / Swagger UI (testing the API in the browser)
- JUnit 5 + MockMvc tests, GitHub Actions (build and tests on every push and Pull Request)
- Maven (Maven Wrapper included)

## How to run

Requirement: **JDK 21** or newer. Maven and Node.js do not have to be installed.

```bash
git clone https://github.com/vistula-team-project-FatihAlkan-79731/First-Java-CRUD-REST
cd First-Java-CRUD-REST

# Windows
mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```

The first start can take a few minutes. When the console shows
`Book Catalog is ready`, open:

| What | URL |
|---|---|
| Vaadin user interface | http://localhost:8080 |
| REST API | http://localhost:8080/api/books |
| Swagger UI (try the API) | http://localhost:8080/swagger-ui.html |
| OpenAPI description | http://localhost:8080/v3/api-docs |
| H2 console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:bookcatalog`) |

Run the tests:

```bash
mvnw.cmd test        # Windows
./mvnw test          # macOS / Linux
```

## Project structure

```
src/main/java/com/example/bookcatalog/
├── BookCatalogApplication.java   # entry point, loads 7 sample books
├── Book.java                     # JPA entity: id, title, author, genre, publicationYear
├── BookRepository.java           # Spring Data repository (search and filter queries)
├── MainView.java, BookEditor.java# Vaadin user interface (unchanged behaviour)
├── BookRestController.java       # REST API: /api/books
├── BookRequest.java              # JSON body for POST/PUT with validation rules
├── BookNotFoundException.java    # -> 404 Not Found
├── ApiExceptionHandler.java      # turns errors into JSON (400, 404)
└── InfoController.java           # GET /api/info
src/test/java/...                 # UI tests + REST API tests (MockMvc)
doc/rest-api/                     # screenshots of the running application
```

How a request is processed:

```
HTTP client (Swagger UI, curl, Postman)          Vaadin UI (browser)
              │  JSON                                    │
              ▼                                          ▼
      BookRestController  ── validation (BookRequest)   MainView / BookEditor
              │                                          │
              └──────────────► BookRepository ◄──────────┘
                                     │
                                     ▼
                              H2 database (books)
```

## API endpoints

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/books` | All books | 200 OK | – |
| GET | `/api/books?title=dune` | Filter by part of the title (case-insensitive) | 200 OK | – |
| GET | `/api/books?author=wicz` | Filter by part of the author name | 200 OK | – |
| GET | `/api/books/{id}` | One book by id | 200 OK | 404, 400 (id is not a number) |
| POST | `/api/books` | Create a book | 201 Created + `Location` header | 400 |
| PUT | `/api/books/{id}` | Update all fields of a book | 200 OK | 400, 404 |
| DELETE | `/api/books/{id}` | Delete a book | 204 No Content | 404 |
| GET | `/api/info` | Application information (no authentication) | 200 OK | – |
| GET | `/api/books/statistics` | Total number of books + contributor's student ID (added by the team partner) | 200 OK | – |

`?title=` is the equivalent of the `?name=` filter from the assignment; both
filters can be combined (`/api/books?title=quo&author=sienk`).

**Validation rules (POST and PUT):** `title` and `author` are required (not empty),
`title` max 200 characters, `author` max 100, `genre` max 50, `publicationYear`
between 0 and 2100. Broken JSON also returns 400.

Error responses are JSON, for example:

```json
{
  "timestamp": "2026-12-01T17:50:29.638Z",
  "status": 404,
  "error": "Not Found",
  "message": "Book with id 8 was not found",
  "path": "/api/books/8",
  "fieldErrors": null
}
```

## Example API requests (curl)

```bash
# All books
curl http://localhost:8080/api/books

# One book
curl http://localhost:8080/api/books/3

# Filter
curl "http://localhost:8080/api/books?title=dune"
curl "http://localhost:8080/api/books?author=wicz"

# Create (201 Created)
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title": "Dune", "author": "Frank Herbert", "genre": "Science Fiction", "publicationYear": 1965}'

# Update (200 OK)
curl -X PUT http://localhost:8080/api/books/8 \
  -H "Content-Type: application/json" \
  -d '{"title": "Dune (2021 edition)", "author": "Frank Herbert", "genre": "Science Fiction", "publicationYear": 2021}'

# Delete (204 No Content)
curl -X DELETE http://localhost:8080/api/books/8

# Error cases
curl -i http://localhost:8080/api/books/999          # 404 Not Found
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" -d '{"title": "", "author": "X"}'   # 400 Bad Request

# Application information
curl http://localhost:8080/api/info
# {"studentId":"79731","applicationName":"Book Catalog REST","version":"1.0.0"}
```

On Windows PowerShell use `curl.exe` instead of `curl`.

## Testing

**Manual tests** were done with **Swagger UI** on the application running locally
(screenshots below). **Automated tests** (`BookRestControllerTests`, MockMvc) check
every endpoint, the filters, the status codes 200/201/204/400/404 and the
validation messages. They run with `mvnw test` and on GitHub Actions for every
push and Pull Request.

## Screenshots (`doc/rest-api/`)

| # | What it shows |
|---|---|
| 01 | [Application running locally (console log + Vaadin UI)](doc/rest-api/01-app-running-locally.png) |
| 02 | [GET /api/books – all books (200)](doc/rest-api/02-get-all-books.jpg) |
| 03 | [GET /api/books/3 – one book (200)](doc/rest-api/03-get-book-by-id.jpg) |
| 04 | [POST /api/books – create "Dune" (201 + Location header)](doc/rest-api/04-post-create-book.jpg) |
| 05 | [The book created through the API is visible in the Vaadin UI (same data)](doc/rest-api/05-ui-shows-book-created-by-api.jpg) |
| 06 | [PUT /api/books/8 – update (200)](doc/rest-api/06-put-update-book.jpg) |
| 07 | [GET /api/books?author=wicz – filtering (200)](doc/rest-api/07-filter-by-author.jpg) |
| 08 | [GET /api/books?title=dune – filtering (200)](doc/rest-api/08-filter-by-title.jpg) |
| 09 | [DELETE /api/books/8 – delete (204)](doc/rest-api/09-delete-book.jpg) |
| 10 | [GET /api/books/8 after delete – error 404 Not Found](doc/rest-api/10-error-404-not-found.jpg) |
| 11 | [POST with empty title and year 3000 – error 400 Bad Request with field errors](doc/rest-api/11-error-400-validation.jpg) |
| 12 | [GET /api/info (200)](doc/rest-api/12-get-info.jpg) |
| 13 | Statistics endpoint – _will be added after the partner's Pull Request is merged_ |

Screenshots of the original First Java CRUD assignment are in [`doc/`](doc/).

## Team collaboration – Pull Requests

- My partner (student ID 79879) implemented `GET /api/books/statistics`
  (`{"totalBooks": …, "contributorStudentId": "79879"}`, counted from the database)
  through a Pull Request, which I reviewed and merged: _link will be added_
- I implemented the equivalent endpoint in my partner's repository through my
  own Pull Request: _link will be added_
