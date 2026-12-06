package pl.edu.vistula.customers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:customer-api-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class CustomerApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired CustomerService service;

    @Test
    void statisticsTracksCustomerCreationAndDeletion() throws Exception {
        MvcResult before = mvc.perform(get("/api/customers/statistics"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
            .andExpect(jsonPath("$.totalCustomers").isNumber())
            .andExpect(jsonPath("$.contributorStudentId").isString())
            .andExpect(jsonPath("$.contributorStudentId").value("73438"))
            .andReturn();
        long baseline = json.readTree(before.getResponse().getContentAsString())
            .get("totalCustomers").asLong();

        MvcResult created = mvc.perform(post("/api/customers").contentType(APPLICATION_JSON).content("""
            {"name": "Statistics Test", "email": "statistics@example.com", "company": "Vistula"}
            """))
            .andExpect(status().isCreated()).andReturn();
        long id = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Statistics Test"));
        mvc.perform(get("/api/customers/statistics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCustomers").value(baseline + 1))
            .andExpect(jsonPath("$.contributorStudentId").value("73438"));

        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/customers/statistics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCustomers").value(baseline));
    }

    @Test
    void restCrudUsesTheSameDataAsTheApplication() throws Exception {
        MvcResult result = mvc.perform(post("/api/customers").contentType(APPLICATION_JSON).content("""
            {"id": 999999, "name": "John Demo", "email": "john@example.com", "company": "Studio"}
            """))
            .andExpect(status().isCreated())
            .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
            .andReturn();

        long id = json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        assertThat(id).isPositive().isNotEqualTo(999999);
        assertThat(result.getResponse().getHeader("Location")).endsWith("/api/customers/" + id);
        assertThat(service.findById(id)).get().extracting(Customer::getName).isEqualTo("John Demo");

        mvc.perform(get("/api/customers")).andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.name == 'John Demo')]").exists());
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("john@example.com"));
        mvc.perform(get("/api/customers").param("name", "jOhN")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("John Demo"));

        mvc.perform(put("/api/customers/{id}", id).contentType(APPLICATION_JSON).content("""
            {"name": "John Updated", "email": "updated@example.com"}
            """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("John Updated"));
        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNoContent())
            .andExpect(content().string(""));
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidInputAndDoesNotCreateOnMissingUpdate() throws Exception {
        mvc.perform(post("/api/customers").contentType(APPLICATION_JSON).content("""
            {"name": " ", "email": "invalid"}
            """))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/customers").contentType(APPLICATION_JSON).content("{"))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/customers/{id}", "invalid")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/customers/{id}", Long.MAX_VALUE).contentType(APPLICATION_JSON).content("""
            {"name": "Missing Customer", "email": "missing@example.com"}
            """))
            .andExpect(status().isNotFound());
        assertThat(service.findByName("Missing Customer")).isEmpty();
    }

    @Test
    void infoIsPublicAndReturnsApplicationMetadata() throws Exception {
        mvc.perform(get("/api/info"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
            .andExpect(jsonPath("$.studentId").value("73952"))
            .andExpect(jsonPath("$.applicationName").value("Customer Directory"))
            .andExpect(jsonPath("$.version", org.hamcrest.Matchers.matchesPattern("\\d+\\.\\d+\\.\\d+")));
    }
}
