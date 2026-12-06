package pl.edu.vistula.customers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
public class InfoController {
    private final ApplicationInfo info;

    public InfoController(
        @Value("${app.student-id}") String studentId,
        @Value("${app.display-name}") String applicationName,
        @Value("${app.version}") String version
    ) {
        info = new ApplicationInfo(studentId, applicationName, version);
    }

    @GetMapping(path = "/api/info", produces = APPLICATION_JSON_VALUE)
    public ApplicationInfo info() {
        return info;
    }

    public record ApplicationInfo(String studentId, String applicationName, String version) { }
}
