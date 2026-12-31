package com.vistula.studymanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class StudyManagerApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private StudyDocRepository docRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        Mockito.when(docRepository.findAll()).thenReturn(List.of());
    }

    @Test
    void validationRejectsBlankTitle() throws Exception {
        String invalidJson = """
                {
                  "title": "",
                  "content": "Valid content"
                }
                """;

        mockMvc.perform(post("/api/sql/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void sqlCrudAndFilterWorkflow() throws Exception {
        String createJson = """
                {
                  "title": "Spring Boot JPA",
                  "content": "Testing relational persistence",
                  "category": "JAVA",
                  "priority": "HIGH"
                }
                """;

        mockMvc.perform(post("/api/sql/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Spring Boot JPA"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/api/sql/notes").param("category", "JAVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("JAVA"));

        mockMvc.perform(patch("/api/sql/notes/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PINNED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PINNED"));

        mockMvc.perform(delete("/api/sql/notes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void statsEndpointReturnsSummary() throws Exception {
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sqlTotal").exists())
                .andExpect(jsonPath("$.nosqlTotal").value(0));
    }
}
