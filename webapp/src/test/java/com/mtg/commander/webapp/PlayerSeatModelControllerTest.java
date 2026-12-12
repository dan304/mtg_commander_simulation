package com.mtg.commander.webapp;

import com.mtg.commander.dto.PlayerSeatDto;
import com.mtg.commander.service.OllamaClient;
import com.mtg.commander.service.PlayerSeatService;
import jakarta.servlet.Filter;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(PlayerSeatModelControllerTest.TestConfig.class)
@TestPropertySource(properties = "app.admin.password=secret")
class PlayerSeatModelControllerTest {
    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, ClockConfig.class, AdminAuthController.class,
            PlayerSeatController.class, PlayerSeatModelController.class})
    static class TestConfig {
        @Bean
        PlayerSeatService seats() {
            return mock(PlayerSeatService.class);
        }

        @Bean
        OllamaClient ollamaClient() {
            return mock(OllamaClient.class);
        }

        @Bean
        static org.springframework.context.support.PropertySourcesPlaceholderConfigurer placeholders() {
            return new org.springframework.context.support.PropertySourcesPlaceholderConfigurer();
        }
    }

    @Autowired private WebApplicationContext context;
    @Autowired private PlayerSeatService seats;
    @Autowired private OllamaClient ollama;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class)).build();
    }

    @Test
    void modelEndpointsRequireAdminSessionAndCsrf() throws Exception {
        mvc.perform(get("/api/admin/seats/ollama-models")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/admin/seats/2/ollama-model").contentType(APPLICATION_JSON)
                .content("{\"ollamaModel\":\"qwen\"}")).andExpect(status().isForbidden());

        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(put("/api/admin/seats/2/ollama-model").session(session).contentType(APPLICATION_JSON)
                .content("{\"ollamaModel\":\"qwen\"}")).andExpect(status().isForbidden());

        when(ollama.listInstalledModels()).thenReturn(List.of("qwen", "llama"));
        mvc.perform(get("/api/admin/seats/ollama-models").session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0]").value("qwen"));
        when(seats.setOllamaModel(2, "qwen")).thenReturn(new PlayerSeatDto(2, false, "qwen"));
        mvc.perform(put("/api/admin/seats/2/ollama-model").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"ollamaModel\":\"qwen\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ollamaModel").value("qwen"));
        when(seats.setOllamaModel(2, null)).thenReturn(new PlayerSeatDto(2, false, null));
        mvc.perform(put("/api/admin/seats/2/ollama-model").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"ollamaModel\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ollamaModel").doesNotExist());
        mvc.perform(put("/api/admin/seats/2/ollama-model").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{}")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/admin/seats/2/ollama-model").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"ollamaModel\":42}")).andExpect(status().isBadRequest());
        when(ollama.listInstalledModels()).thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE));
        mvc.perform(get("/api/admin/seats/ollama-models").session(session))
                .andExpect(status().isServiceUnavailable());
    }
}
