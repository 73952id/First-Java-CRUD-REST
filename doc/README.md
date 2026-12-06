# Verification evidence

Maven passed all 11 tests, including the REST integration tests. The screenshots below show the Vaadin UI and actual HTTP responses from local Spring Boot runs using an in-memory H2 database. The HTTP client was Node.js Fetch.

| Evidence | What it shows |
| --- | --- |
| [Running application](01-running-application.png) | Vaadin displays the demo customer created through POST. |
| [List, create, and read](02-list-create-read.png) | GET list and GET by ID return 200. POST returns 201 and a Location header. |
| [Filter and update](03-filter-update.png) | A mixed-case name substring finds the demo customer. PUT returns the updated customer and 200. |
| [Delete and errors](04-delete-errors.png) | DELETE returns 204. GET after deletion returns 404. An invalid POST returns 400. |
| [Application information](05-application-info.png) | The public endpoint returns the student ID, app name, and version. |
| [Customer statistics](06-customer-statistics.png) | The count increases by one after POST and returns to its original value after DELETE. Each statistics response reports contributor student ID `73438`. |
