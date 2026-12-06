# Verification evidence

Capture the running Vaadin UI and the actual HTTP requests and responses against the same local instance. Show the method, URL, status and JSON where applicable. Use demo data.

| Evidence | Actions to capture |
| --- | --- |
| Application | Open the Vaadin customer grid and verify records are visible. |
| Create and read | GET the list, POST a demo customer, and GET the returned ID. Verify the row appears in Vaadin after a refresh. |
| Filter and update | Query by a mixed-case name substring and PUT an update to the demo customer. |
| Delete and errors | DELETE the demo customer, GET the deleted ID for 404, and send an invalid POST for 400. |
| Statistics | After merging the teammate PR, capture the real count before and after creating or deleting a demo customer. Verify the contributor ID. |

The statistics capture is pending the incoming teammate Pull Request.
