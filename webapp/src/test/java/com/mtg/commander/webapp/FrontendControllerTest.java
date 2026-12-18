package com.mtg.commander.webapp;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FrontendControllerTest {
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new FrontendController()).build();

    @ParameterizedTest
    @ValueSource(strings = {"/cmdgame", "/database-overview", "/deckassignment", "/cardAreaPreview",
            "/activeGameAdministration", "/endpoints-overview"})
    void forwardsAngularRoutes(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/not-a-route", "/missing.js"})
    void doesNotForwardApiOrMissingAssets(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }
}
