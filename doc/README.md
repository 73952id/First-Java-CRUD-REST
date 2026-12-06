# Verification evidence

Maven passed all 10 tests, including the REST integration tests. The screenshots below show the real Vaadin UI and HTTP responses from the same local Spring Boot instance with a separate in-memory H2 database. The HTTP client was Node.js Fetch. The capture renders the request and response data returned by the running app.

| Evidence | What it shows |
| --- | --- |
| [Running application](01-running-application.png) | Vaadin displays the demo customer created through POST. |
| [List, create, and read](02-list-create-read.png) | GET list and GET by ID return 200. POST returns 201 and a Location header. |
| [Filter and update](03-filter-update.png) | A mixed-case name substring finds the demo customer. PUT returns the updated customer and 200. |
| [Delete and errors](04-delete-errors.png) | DELETE returns 204. GET after deletion returns 404. An invalid POST returns 400. |
| [Application information](05-application-info.png) | The public endpoint returns the student ID, app name, and version. |

The statistics capture is pending the incoming teammate Pull Request. After merging, capture the count before creating a demo customer, after creating it, and after deleting it. Verify the count increases by one and returns to its starting value, and that the response shows the contributor's student ID.
