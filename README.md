# Customer Directory — First Java CRUD REST

Vistula Team Project – IT · student ID **73952** · version **1.1.0**

Customer Directory uses Spring Boot, Vaadin, Spring Data JPA, and H2. The browser UI and JSON API use the same customer service and database.

## Run locally

Install JDK 21 or a newer compatible JDK, and set `JAVA_HOME` to it. The Maven Wrapper downloads Maven and dependencies on the first run. Vaadin can also download frontend tooling.

| Command | Windows PowerShell | macOS/Linux |
| --- | --- | --- |
| Test | `.\mvnw.cmd clean test` | `./mvnw clean test` |
| Start | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

Open [Customer Directory](http://127.0.0.1:8080/) and [application information](http://127.0.0.1:8080/api/info). Stop the app with Ctrl+C. The database is stored in `data/customer-directory.mv.db`. The app adds three example customers on startup whenever the database is empty. Tests use separate in-memory databases.

## REST API

A customer has an integer `id`, a required `name`, a required valid `email`, and an optional `company`. Use `Content-Type: application/json` for POST and PUT. The database assigns IDs. PUT replaces all editable fields and takes the ID from the URL. The name filter matches a case-insensitive substring. An empty result is `[]`.

| Method | Path | Successful response |
| --- | --- | --- |
| GET | `/api/customers` | `200 OK`, list of customers |
| GET | `/api/customers/{id}` | `200 OK`, customer |
| POST | `/api/customers` | `201 Created`, customer and `Location` header |
| PUT | `/api/customers/{id}` | `200 OK`, updated customer |
| DELETE | `/api/customers/{id}` | `204 No Content` |
| GET | `/api/customers?name=John` | `200 OK`, matching customers |
| GET | `/api/customers/statistics` | `200 OK`, numeric `totalCustomers` and `contributorStudentId` |
| GET | `/api/info` | `200 OK`, `studentId`, `applicationName`, `version` without authentication |

Malformed JSON, validation errors, and nonnumeric IDs produce `400 Bad Request`. A missing customer produces `404 Not Found` on GET, PUT with a valid body, and DELETE.

## Example requests

These examples use Bash and curl. Set `id` to the ID returned by POST before running the remaining commands.

```bash
base=http://127.0.0.1:8080
curl -i "$base/api/info"
curl -i "$base/api/customers"
curl -i "$base/api/customers/statistics"
curl -i -X POST "$base/api/customers" -H 'Content-Type: application/json'   -d '{"name":"John Demo","email":"john@example.com","company":"Studio"}'
id=4 # Replace with the ID from the POST response
curl -i "$base/api/customers/$id"
curl -i "$base/api/customers?name=jOhN"
curl -i -X PUT "$base/api/customers/$id" -H 'Content-Type: application/json'   -d '{"name":"John Updated","email":"updated@example.com"}'
curl -i -X DELETE "$base/api/customers/$id"
curl -i "$base/api/customers/$id" # 404 after deletion
curl -i -X POST "$base/api/customers" -H 'Content-Type: application/json'   -d '{"name":"","email":"invalid"}' # 400
```

## Verification and collaboration

See [verification evidence](doc/README.md) and [the teammate prompts](TEAMMATE-PROMPTS.md). The import is based on the ZIP of the original project.

- [Incoming statistics PR by Valeriia, student ID 73438](https://github.com/73952id/First-Java-CRUD-REST/pull/1) — merged. The endpoint counts customers in the same H2 database used by the UI and CRUD API.
- [Outgoing statistics PR by Maria, student ID 73952](https://github.com/valeriia73438/First-Java-CRUD-REST/pull/1) — merged. The teammate's project manages students and exposes `GET /api/students/statistics`.

Submit only the public repository URL as Online text in Platon.
