package com.mtg.commander.webapp;

import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.AiGameInformationService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import jakarta.servlet.http.Cookie;

import static org.mockito.Mockito.mock;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(AdminSecurityTest.TestConfig.class)
@org.springframework.test.context.TestPropertySource(properties = {"app.admin.password=secret",
        "app.human-origins=http://localhost:4201"})
class AdminSecurityTest {
    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, ClockConfig.class, AdminAuthController.class,
            PlayerSeatController.class, AiGameController.class})
    static class TestConfig {
        @Bean
        PlayerSeatService playerSeatService() {
            return mock(PlayerSeatService.class);
        }

        @Bean
        AiGameInformationService aiGameInformationService() {
            return mock(AiGameInformationService.class);
        }

        @Bean
        static org.springframework.context.support.PropertySourcesPlaceholderConfigurer placeholders() {
            return new org.springframework.context.support.PropertySourcesPlaceholderConfigurer();
        }
    }

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void adminRoutesRejectMissingCredentialsAndApiKeys() throws Exception {
        mvc.perform(get("/api/admin/seats")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/seats").header("X-Api-Key", "seat-key")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/seats").header("Origin", "http://localhost:4201"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void humanSessionCannotChangeStateWithoutCsrfToken() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");

        mvc.perform(get("/api/admin/seats").session(human)).andExpect(status().isOk());
        mvc.perform(put("/api/admin/seats/1/human").session(human).contentType(APPLICATION_JSON)
                .content("{\"human\":false}")).andExpect(status().isForbidden());
        mvc.perform(put("/api/admin/seats/1/human").session(human).contentType(APPLICATION_JSON)
                .content("{\"human\":false}").cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isOk());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"nope\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void humanSessionDoesNotGrantAiIdentity() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();

        mvc.perform(get("/api/ai/v1/me/hand").session(human)).andExpect(status().isUnauthorized());
    }

    @Test
    void publicGameReadsNeedNoCredentials() throws Exception {
        mvc.perform(get("/api/ai/v1/game/state")).andExpect(status().isOk());
    }
}
