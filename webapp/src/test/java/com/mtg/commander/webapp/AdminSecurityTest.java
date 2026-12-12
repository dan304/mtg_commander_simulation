package com.mtg.commander.webapp;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.AiGameInformationService;
import com.mtg.commander.service.AiMulliganService;
import com.mtg.commander.service.AiMessageService;
import com.mtg.commander.repository.AdminMessageTemplateRepository;
import com.mtg.commander.dto.AiGameDtos;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import jakarta.servlet.http.Cookie;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringJUnitWebConfig(AdminSecurityTest.TestConfig.class)
@org.springframework.test.context.TestPropertySource(properties = {"app.admin.password=secret",
        "app.human-origins=http://localhost:4201"})
class AdminSecurityTest {
    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, ClockConfig.class, AdminAuthController.class,
            PlayerSeatController.class, AiGameController.class, AdminMulliganController.class,
            AiMulliganController.class, AdminMessageTemplateController.class, AdminActiveGameController.class,
            AdminAiMessageController.class})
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
        AiMulliganService aiMulliganService() {
            return mock(AiMulliganService.class);
        }

        @Bean
        AdminMessageTemplateRepository adminMessageTemplateRepository() {
            return mock(AdminMessageTemplateRepository.class);
        }

        @Bean
        AiMessageService aiMessageService() {
            return mock(AiMessageService.class);
        }

        @Bean
        static org.springframework.context.support.PropertySourcesPlaceholderConfigurer placeholders() {
            return new org.springframework.context.support.PropertySourcesPlaceholderConfigurer();
        }
    }

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private AiMulliganService mulligans;
    @Autowired
    private PlayerSeatService seats;
    @Autowired
    private AiGameInformationService gameInformation;
    @Autowired
    private AiMessageService aiMessageService;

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
        mvc.perform(get("/api/admin/ai/mulligans").header("X-Api-Key", "seat-key"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/message-templates").header("X-Api-Key", "seat-key"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/active-game")).andExpect(status().isUnauthorized());
    }

    @Test
    void humanSessionCannotChangeStateWithoutCsrfToken() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");

        mvc.perform(get("/api/admin/seats").session(human)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/message-templates").session(human)).andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        when(gameInformation.getGameState()).thenReturn(new AiGameDtos.GameState("save", 2, "MAIN1", 3, 5));
        mvc.perform(get("/api/admin/active-game").session(human).header("Origin", "http://localhost:4201"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.currentPlayerId").value(3))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string("Access-Control-Allow-Origin", "http://localhost:4201"));
        mvc.perform(put("/api/admin/seats/1/human").session(human).contentType(APPLICATION_JSON)
                .content("{\"human\":false}")).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/ai/mulligans/1/decision").session(human).contentType(APPLICATION_JSON)
                .content("{\"approve\":true}")).andExpect(status().isForbidden());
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
        mvc.perform(post("/api/ai/v1/me/mulligan").session(human)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ai/v1/me/mulligan/bottom").session(human).contentType(APPLICATION_JSON)
                .content("{\"cardIds\":[1]}")).andExpect(status().isUnauthorized());
    }

    @Test
    void publicGameReadsNeedNoCredentials() throws Exception {
        mvc.perform(get("/api/ai/v1/game/state")).andExpect(status().isOk());
    }

    @Test
    void mulliganQueueShowsOnlyMetadataAndAiIdentityComesFromTheKey() throws Exception {
        when(seats.findSeatByApiKey("seat-key")).thenReturn(Optional.of(2));
        var pending = new AiMulliganService.Status(2, "PENDING", 1, 0);
        var approved = new AiMulliganService.Status(2, "APPROVED", 1, 0);
        when(mulligans.list()).thenReturn(List.of(pending));
        when(mulligans.decide(2, true)).thenReturn(approved);
        when(mulligans.requestOrDraw(2)).thenReturn(new AiMulliganService.Result(pending, List.of(), 3));
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");

        mvc.perform(get("/api/admin/ai/mulligans").session(human))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].seat").value(2))
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].cards").doesNotExist());
        mvc.perform(post("/api/admin/ai/mulligans/2/decision").session(human)
                        .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                        .content("{\"approve\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(post("/api/ai/v1/me/mulligan").header("X-Api-Key", "seat-key"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.request.seat").value(2))
                .andExpect(jsonPath("$.cards").isEmpty());
    }

    @Test
    void aiMessageEndpointRejectsUnauthenticatedRequests() throws Exception {
        // CSRF protection rejects unauthenticated state-changing requests first.
        mvc.perform(post("/api/admin/ai/messages").contentType(APPLICATION_JSON)
                .content("{\"targetSeat\":2,\"message\":\"hello\"}"))
                .andExpect(status().isForbidden());

        // An AI key also cannot bypass CSRF protection on the admin endpoint.
        mvc.perform(post("/api/admin/ai/messages").header("X-Api-Key", "seat-key")
                .contentType(APPLICATION_JSON).content("{\"targetSeat\":2,\"message\":\"hello\"}"))
                .andExpect(status().isForbidden());

        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/admin/ai/messages").header("X-Api-Key", "seat-key")
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content("{\"targetSeat\":2,\"message\":\"hello\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aiMessageEndpointRequiresCsrfTokenForStateChange() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");

        // Without CSRF token, should be forbidden (state-changing POST)
        mvc.perform(post("/api/admin/ai/messages").session(human).contentType(APPLICATION_JSON)
                .content("{\"targetSeat\":2,\"message\":\"hello\"}"))
                .andExpect(status().isForbidden());

        // With CSRF token, should proceed to service layer
        AiAdminQueueItem mockItem = new AiAdminQueueItem();
        mockItem.setId(1L);
        mockItem.setKind("MOVE");
        when(aiMessageService.sendMessage(2, "hello")).thenReturn(mockItem);

        mvc.perform(post("/api/admin/ai/messages").session(human)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content("{\"targetSeat\":2,\"message\":\"hello\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.queueItemId").value(1))
                .andExpect(jsonPath("$.kind").value("MOVE"));
    }

    @Test
    void aiMessageEndpointValidatesRequestBody() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");

        // Missing targetSeat
        mvc.perform(post("/api/admin/ai/messages").session(human)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content("{\"message\":\"hello\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("targetSeat is required."));

        // Missing message
        mvc.perform(post("/api/admin/ai/messages").session(human)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content("{\"targetSeat\":2}"))
                .andExpect(status().isBadRequest());

        // Blank message
        mvc.perform(post("/api/admin/ai/messages").session(human)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content("{\"targetSeat\":2,\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }
}
