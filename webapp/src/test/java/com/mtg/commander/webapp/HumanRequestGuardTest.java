package com.mtg.commander.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HumanRequestGuardTest {
    private final HumanRequestGuard guard = new HumanRequestGuard("http://localhost:4201");

    private MockHttpServletRequest browserRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("127.0.0.1");
        request.addHeader("Origin", "http://localhost:4201");
        return request;
    }

    @Test
    void acceptsBrowserRequestFromFrontend() {
        assertThatCode(() -> guard.requireHuman(browserRequest())).doesNotThrowAnyException();
    }

    @Test
    void rejectsRequestsCarryingAnApiKey() {
        MockHttpServletRequest bearer = browserRequest();
        bearer.addHeader("Authorization", "Bearer abc");
        MockHttpServletRequest header = browserRequest();
        header.addHeader("X-Api-Key", "abc");

        assertThatThrownBy(() -> guard.requireHuman(bearer)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> guard.requireHuman(header)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void rejectsMissingOrForeignOriginAndRemoteHosts() {
        MockHttpServletRequest noOrigin = new MockHttpServletRequest();
        noOrigin.setRemoteAddr("127.0.0.1");
        MockHttpServletRequest foreign = browserRequest();
        foreign.removeHeader("Origin");
        foreign.addHeader("Origin", "http://evil.example");
        MockHttpServletRequest remote = browserRequest();
        remote.setRemoteAddr("192.168.1.20");

        assertThatThrownBy(() -> guard.requireHuman(noOrigin)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> guard.requireHuman(foreign)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> guard.requireHuman(remote)).isInstanceOf(ResponseStatusException.class);
    }
}
