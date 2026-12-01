package com.aydanas.tracker.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JobApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobApplicationRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    private long createApplication(String company) throws Exception {
        String json = """
                {"company": "%s", "position": "Java Full-Stack Intern", "location": "Lyon"}
                """.formatted(company);
        String body = mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("TO_APPLY"))
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    @Test
    void createsAndListsApplications() throws Exception {
        createApplication("Thales");
        createApplication("Sopra Steria");

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void rejectsApplicationWithoutCompany() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position\": \"DevOps Intern\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void movingToAppliedStampsTheDateAndUpdatesStats() throws Exception {
        long id = createApplication("Zenika");

        mockMvc.perform(patch("/api/applications/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"APPLIED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andExpect(jsonPath("$.appliedOn", notNullValue()));

        mockMvc.perform(get("/api/applications/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.APPLIED").value(1))
                .andExpect(jsonPath("$.TO_APPLY").value(0));

        mockMvc.perform(get("/api/applications").param("status", "APPLIED"))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void returns404ForUnknownApplication() throws Exception {
        mockMvc.perform(get("/api/applications/{id}", 9999))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesAnApplication() throws Exception {
        long id = createApplication("Capgemini");

        mockMvc.perform(delete("/api/applications/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/applications/{id}", id))
                .andExpect(status().isNotFound());
    }
}
