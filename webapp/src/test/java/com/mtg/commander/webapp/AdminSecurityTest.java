package com.mtg.commander.webapp;

import com.mtg.commander.model.AiAdminQueueItem;
import com.mtg.commander.service.PlayerSeatService;
import com.mtg.commander.service.AiGameInformationService;
import com.mtg.commander.service.AiMulliganService;
import com.mtg.commander.service.AiMessageService;
import com.mtg.commander.service.OrchestratorService;
import com.mtg.commander.service.DecisionRoutingService;
import com.mtg.commander.service.ActionProposalService;
import com.mtg.commander.service.AccessRecordService;
import com.mtg.commander.service.PublicGameEventService;
import com.mtg.commander.service.HumanScryService;
import com.mtg.commander.service.HumanInteractionService;
import com.mtg.commander.service.DiscardDecisionService;
import com.mtg.commander.service.DrawActionService;
import com.mtg.commander.repository.AdminMessageTemplateRepository;
import com.mtg.commander.dto.AiGameDtos;
import com.mtg.commander.dto.OrchestratorDtos;
import com.mtg.commander.dto.PlayerSeatDto;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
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
            AdminAiMessageController.class, OrchestratorController.class, ActionProposalController.class,
            AdminAccessController.class, AdminDatabaseBackupController.class, PlayerDecisionController.class,
            PlayerLoginController.class, HumanScryController.class, AdminControlController.class,
            PlayerInteractionController.class, DiscardDecisionController.class})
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
        OrchestratorService orchestratorService() {
            return mock(OrchestratorService.class);
        }

        @Bean
        DecisionRoutingService decisionRoutingService() {
            return mock(DecisionRoutingService.class);
        }

        @Bean
        PublicGameEventService publicGameEventService() {
            return mock(PublicGameEventService.class);
        }

        @Bean
        ActionProposalService actionProposalService() {
            return mock(ActionProposalService.class);
        }

        @Bean
        AccessRecordService accessRecordService() {
            return mock(AccessRecordService.class);
        }

        @Bean
        DrawActionService drawActionService() {
            return mock(DrawActionService.class);
        }

        @Bean
        SeatAccessService seatAccessService() {
            return mock(SeatAccessService.class);
        }

        @Bean
        HumanDecisionController humanDecisionController() {
            return mock(HumanDecisionController.class);
        }

        @Bean
        HumanScryService humanScryService() {
            return mock(HumanScryService.class);
        }

        @Bean
        HumanInteractionService humanInteractionService() {
            return mock(HumanInteractionService.class);
        }

        @Bean
        DiscardDecisionService discardDecisionService() {
            return mock(DiscardDecisionService.class);
        }

        @Bean
        DatabaseBackupService databaseBackupService() {
            return mock(DatabaseBackupService.class);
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
    @Autowired
    private ActionProposalService actionProposals;
    @Autowired
    private OrchestratorService orchestrator;
    @Autowired
    private AccessRecordService accessRecords;
    @Autowired
    private DatabaseBackupService databaseBackups;
    @Autowired
    private PublicGameEventService publicEvents;
    @Autowired
    private SeatAccessService seatAccess;
    @Autowired
    private HumanDecisionController humanDecisions;
    @Autowired
    private HumanScryService humanScries;
    @Autowired
    private HumanInteractionService interactions;
    @Autowired
    private DiscardDecisionService discards;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(seatAccess, humanDecisions, interactions, seats, discards);
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @Test
    void controlIsAdminOnlyAndSkipResetsOnLogin() throws Exception {
        mvc.perform(get("/api/admin/control")).andExpect(status().isUnauthorized());
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        when(seats.adminControlledSeats()).thenReturn(List.of(1, 2));
        mvc.perform(get("/api/admin/control").session(session))
                .andExpect(jsonPath("$.skipApproval").value(false))
                .andExpect(jsonPath("$.adminControlledSeats[1]").value(2));
        mvc.perform(put("/api/admin/control/approval").session(session).contentType(APPLICATION_JSON)
                .content("{\"skipApproval\":true}")).andExpect(status().isForbidden());
        mvc.perform(put("/api/admin/control/approval").session(session).cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON)
                .content("{\"skipApproval\":true}")).andExpect(jsonPath("$.skipApproval").value(true));
        mvc.perform(post("/api/admin/login").session(session).contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/control").session(session)).andExpect(jsonPath("$.skipApproval").value(false));
    }

    @Test
    void interactionRequiresCsrfAndAdminSeatSelection() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        String body = "{\"slotKey\":\"game\",\"gameVersion\":1,\"seat\":1,\"action\":\"SET_LIFE\",\"amount\":30}";
        mvc.perform(post("/api/player/interactions").session(session).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        when(seatAccess.authenticatedAsHumanAdmin()).thenReturn(true);
        when(seats.adminControlledSeats()).thenReturn(List.of(2));
        mvc.perform(post("/api/player/interactions").session(session).cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        when(seats.adminControlledSeats()).thenReturn(List.of(1));
        mvc.perform(post("/api/player/interactions").session(session).cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        verify(interactions).submit(new HumanInteractionService.Request("game", 1L, 1, "SET_LIFE", 30,
                null, null, null, null, null, null, null), HumanInteractionService.Actor.ADMIN, false);
    }

    @Test
    void pinInteractionRequiresCsrfAndNeverUsesAdminSkipFlag() throws Exception {
        when(seats.verifyPin(1, "1234")).thenReturn(true);
        when(seatAccess.authenticatedPlayerSeat()).thenReturn(1);
        MvcResult login = mvc.perform(post("/api/player/login").contentType(APPLICATION_JSON)
                .content("{\"seat\":1,\"pin\":\"1234\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        session.setAttribute(AdminControlController.SKIP_APPROVAL, true);
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        String body = "{\"slotKey\":\"game\",\"gameVersion\":1,\"seat\":1,\"action\":\"SET_LIFE\",\"amount\":30}";
        mvc.perform(post("/api/player/interactions").session(session).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/player/interactions").session(session).cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        verify(interactions).submit(new HumanInteractionService.Request("game", 1L, 1, "SET_LIFE", 30,
                null, null, null, null, null, null, null), HumanInteractionService.Actor.AUTHENTICATED_PLAYER, false);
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
    void anonymousPlayerSessionReportsProtectionAndIssuesCsrfCookie() throws Exception {
        when(seats.hasProtectedSeats()).thenReturn(true);
        MvcResult result = mvc.perform(get("/api/player/session"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.hasProtectedSeats").value(true)).andReturn();
        assertThat(result.getResponse().getCookie("XSRF-TOKEN")).isNotNull();
    }

    @Test
    void playerDecisionResponseRequiresCsrfAndSeatAuthorization() throws Exception {
        String path = "/api/player/decisions/12/respond";
        String body = "{\"seat\":1,\"slotKey\":\"game\",\"response\":\"{}\"}";
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post(path).session(human).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post(path).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                        .contentType(APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
        when(seatAccess.authenticatedAsHumanAdmin()).thenReturn(true);
        when(seats.adminControlledSeats()).thenReturn(List.of(1));
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(1, true, null, false)));
        mvc.perform(post(path).session(human).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                        .contentType(APPLICATION_JSON).content(body)).andExpect(status().isOk());
        verify(humanDecisions).respondStructured(1, 12, "game", "{}");
    }

    @Test
    void scryCreationRequiresAdminAndPlayerMutationsRequireCsrf() throws Exception {
        String start = "{\"slotKey\":\"game\",\"gameVersion\":1,\"seat\":1,\"amount\":2,\"libraryIds\":[1,2]}";
        mvc.perform(post("/api/admin/scry").contentType(APPLICATION_JSON).content(start))
                .andExpect(status().isForbidden());
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/admin/scry").session(session).contentType(APPLICATION_JSON).content(start))
                .andExpect(status().isForbidden());
        when(seatAccess.authenticatedAsHumanAdmin()).thenReturn(true);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(1, true, null, false)));
        mvc.perform(post("/api/admin/scry").session(session).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content(start)).andExpect(status().isOk());
        String layout = "{\"version\":0,\"stack\":[],\"top\":[1],\"bottom\":[2]}";
        mvc.perform(put("/api/player/scry/7").param("slotKey", "game").param("seat", "1")
                .session(session).contentType(APPLICATION_JSON).content(layout)).andExpect(status().isForbidden());
        mvc.perform(put("/api/player/scry/7").param("slotKey", "game").param("seat", "1").session(session)
                .cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .contentType(APPLICATION_JSON).content(layout)).andExpect(status().isOk());
        verify(humanScries).update("game", 1, 7L,
                new HumanScryService.Layout(0, List.of(), List.of(1L), List.of(2L)));
    }

    @Test
    void discardEndpointsEnforceCsrfAndSeatBoundaries() throws Exception {
        MvcResult login = mvc.perform(post("/api/player/login").contentType(APPLICATION_JSON)
                        .content("{\"seat\":1,\"pin\":\"1234\"}"))
                .andExpect(status().isUnauthorized()).andReturn();
        when(seats.verifyPin(1, "1234")).thenReturn(true);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(1, true, null, true),
                new PlayerSeatDto(2, false, null, false), new PlayerSeatDto(3, true, null, true)));
        when(seatAccess.authenticatedPlayerSeat()).thenReturn(1);
        login = mvc.perform(post("/api/player/login").contentType(APPLICATION_JSON)
                        .content("{\"seat\":1,\"pin\":\"1234\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        String selection = "{\"version\":0,\"cardIds\":[7]}";
        String path = "/api/player/discards/12/select";
        mvc.perform(post(path).session(session).param("slotKey", "game").param("seat", "1")
                .contentType(APPLICATION_JSON).content(selection)).andExpect(status().isForbidden());
        mvc.perform(post(path).session(session).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .param("slotKey", "game").param("seat", "3").contentType(APPLICATION_JSON).content(selection))
                .andExpect(status().isForbidden());
        mvc.perform(post(path).session(session).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                .param("slotKey", "game").param("seat", "1").contentType(APPLICATION_JSON).content(selection))
                .andExpect(status().isOk());
        verify(discards).select("game", 1, 12, new DiscardDecisionService.Selection(0, List.of(7L)));

        mvc.perform(post("/api/admin/discards/12/approve").session(session).cookie(xsrf)
                .header("X-XSRF-TOKEN", xsrf.getValue()).param("slotKey", "game").param("seat", "1")
                .contentType(APPLICATION_JSON).content("{\"version\":0}")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/discards").session(session).param("slotKey", "game").param("seat", "2"))
                .andExpect(status().isForbidden());
        MvcResult adminLogin = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession();
        mvc.perform(get("/api/admin/discards").session(adminSession).param("slotKey", "game").param("seat", "2"))
                .andExpect(status().isOk());
        verify(discards).pending("game", 2);
        when(seats.findSeatByApiKey("ai-key")).thenReturn(Optional.of(2));
        when(seats.findSeatByApiKey("human-key")).thenReturn(Optional.of(1));
        mvc.perform(get("/api/ai/v1/me/discards").param("slotKey", "game")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/ai/v1/me/discards").header("X-Api-Key", "human-key").param("slotKey", "game"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/ai/v1/me/discards/12/select").header("X-Api-Key", "ai-key")
                .param("slotKey", "game").param("seat", "1").contentType(APPLICATION_JSON).content(selection))
                .andExpect(status().isOk());
        verify(discards).select("game", 2, 12, new DiscardDecisionService.Selection(0, List.of(7L)));
    }

    @Test
    void playerLoginIssuesCsrfCookieForDecisionResponses() throws Exception {
        when(seats.verifyPin(1, "1234")).thenReturn(true);
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(1, true, null, true)));
        when(seatAccess.authenticatedPlayerSeat()).thenReturn(1);
        MvcResult login = mvc.perform(post("/api/player/login").contentType(APPLICATION_JSON)
                        .content("{\"seat\":1,\"pin\":\"1234\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrf).isNotNull();
        String path = "/api/player/decisions/12/respond";
        String body = "{\"seat\":1,\"slotKey\":\"game\",\"response\":\"{}\"}";
        mvc.perform(post(path).session(session).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post(path).session(session).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                        .contentType(APPLICATION_JSON).content(body)).andExpect(status().isOk());
    }

    @Test
    void publicEventManagementRequiresAdminSessionAndCsrf() throws Exception {
        String path = "/api/admin/orchestrator/events?slotKey=game";
        String body = "{\"description\":\"Player 2 drew a card\"}";
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post(path).session(human).contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mvc.perform(post(path).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                        .contentType(APPLICATION_JSON).content(body)).andExpect(status().isUnauthorized());
        mvc.perform(post(path).session(human).cookie(xsrf).header("X-XSRF-TOKEN", xsrf.getValue())
                        .contentType(APPLICATION_JSON).content(body)).andExpect(status().isCreated());
        verify(publicEvents).addManual("game", "Player 2 drew a card");
    }

    @Test
    void accessDecisionsRequireAdminSessionAndCsrf() throws Exception {
        String decision = "{\"approve\":true,\"reason\":\"Three only\",\"amount\":3}";
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/admin/ai/access-requests/12/queue-decision").session(human)
                        .contentType(APPLICATION_JSON).content(decision))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/ai/access-requests/12/queue-decision").cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON).content(decision))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/ai/access-requests/12/queue-decision").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()).contentType(APPLICATION_JSON).content(decision))
                .andExpect(status().isNoContent());
        verify(accessRecords).decideFromQueue(12L, true, 3, "Three only");
    }

    @Test
    void databaseBackupRequiresAdminSessionAndCsrf() throws Exception {
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/admin/database/backup").session(human)).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/database/backup").cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue())).andExpect(status().isUnauthorized());
        when(databaseBackups.createBackup()).thenReturn(new DatabaseBackupService.BackupResult("backup.dump"));
        mvc.perform(post("/api/admin/database/backup").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.fileName").value("backup.dump"));
        verify(databaseBackups).createBackup();
    }

    @Test
    void orchestratorAndActionRoutesRequireAdminSessionAndCsrf() throws Exception {
        mvc.perform(get("/api/orchestrator/decisions/pending")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/orchestrator/decisions/pending").header("X-Api-Key", "seat-key"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/orchestrator/decisions/pending").header("X-Api-Key", "seat-key"))
                .andExpect(status().isUnauthorized());
        MvcResult login = mvc.perform(post("/api/admin/login").contentType(APPLICATION_JSON)
                .content("{\"password\":\"secret\"}")).andExpect(status().isOk()).andReturn();
        MockHttpSession human = (MockHttpSession) login.getRequest().getSession();
        Cookie xsrf = login.getResponse().getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/orchestrator/decisions/1/route").session(human))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/orchestrator/decisions/1/route").session(human))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/orchestrator/decisions/1/route").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/admin/orchestrator/decisions/pending").session(human).param("slotKey", "save"))
                .andExpect(status().isOk());
        verify(orchestrator).getAllPendingDecisions("save");
        mvc.perform(post("/api/actions/proposals/1/approve").session(human))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/actions/proposals/1/approve").cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/actions/proposals/1/approve").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/actions/request-cast-spell").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()).header("X-Api-Key", "invalid")
                        .contentType(APPLICATION_JSON).content("{\"cardName\":\"Test\"}"))
                .andExpect(status().isUnauthorized());
        when(seats.findSeatByApiKey("seat-three")).thenReturn(Optional.of(3));
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(3, true)));
        mvc.perform(post("/api/actions/request-cast-spell").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()).header("X-Api-Key", "seat-three")
                        .contentType(APPLICATION_JSON).content("{\"cardName\":\"Test\"}"))
                .andExpect(status().isForbidden());
        when(seats.listSeats()).thenReturn(List.of(new PlayerSeatDto(3, false)));
        mvc.perform(post("/api/actions/request-cast-spell").session(human).cookie(xsrf)
                        .header("X-XSRF-TOKEN", xsrf.getValue()).header("X-Api-Key", "seat-three")
                        .contentType(APPLICATION_JSON).content("{\"cardName\":\"Test\"}"))
                .andExpect(status().isCreated());
        verify(actionProposals).proposeCastSpell(3,
                new OrchestratorDtos.ProposeCastSpellRequest("Test", null, null));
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
        AiMulliganService.Status pending = new AiMulliganService.Status(2, "PENDING", 1, 0);
        AiMulliganService.Status approved = new AiMulliganService.Status(2, "APPROVED", 1, 0);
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
