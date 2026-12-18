package com.mtg.commander.webapp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "COMMANDER_TEST_DATABASE_URL", matches = "jdbc:postgresql:.*")
@SpringBootTest(properties = "app.admin.password=template-test-password")
@AutoConfigureMockMvc
class AdminMessageTemplateIntegrationTest {
    @Autowired MockMvc mvc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("COMMANDER_TEST_DATABASE_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("COMMANDER_TEST_DATABASE_USER"));
        registry.add("spring.datasource.password", () -> System.getenv("COMMANDER_TEST_DATABASE_PASSWORD"));
    }

    @Test
    void migrationProvidesTemplatesThroughAuthenticatedEndpoint() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                        .content("{\"password\":\"template-test-password\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();

        mvc.perform(get("/api/admin/message-templates").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(15)))
                .andExpect(jsonPath("$[2].title").value("Start Turn - Draw Step"))
                .andExpect(jsonPath("$[2].content").isNotEmpty())
                .andExpect(jsonPath("$[12].title").value("Target Creature Will Be Removed"));
    }
}
