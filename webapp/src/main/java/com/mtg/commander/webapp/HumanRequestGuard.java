package com.mtg.commander.webapp;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;

/**
 * Allows only the human using the browser UI to manage seats and api keys.
 * Requests carrying an api key (AI clients), requests from other hosts and requests that
 * do not originate from the configured frontend origin are rejected.
 */
@Component
public class HumanRequestGuard {
    private final List<String> allowedOrigins;

    public HumanRequestGuard(
            @Value("${app.human-origins:http://localhost:4201,http://localhost:8080}") String allowedOrigins) {
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList();
    }

    public void requireHuman(HttpServletRequest request) {
        if (request.getHeader(HttpHeaders.AUTHORIZATION) != null || request.getHeader("X-Api-Key") != null) {
            throw forbidden();
        }
        if (!isLoopback(request.getRemoteAddr())) {
            throw forbidden();
        }
        String source = request.getHeader(HttpHeaders.ORIGIN);
        if (source == null) {
            source = request.getHeader(HttpHeaders.REFERER);
        }
        if (!isAllowedSource(source)) {
            throw forbidden();
        }
    }

    private boolean isAllowedSource(String source) {
        if (source == null || source.isBlank()) {
            return false;
        }
        try {
            URI uri = URI.create(source);
            if (uri.getScheme() == null || uri.getHost() == null) {
                return false;
            }
            String origin = uri.getScheme() + "://" + uri.getHost() + (uri.getPort() >= 0 ? ":" + uri.getPort() : "");
            return allowedOrigins.contains(origin);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static boolean isLoopback(String address) {
        try {
            return address != null && InetAddress.getByName(address).isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the human player may do this");
    }
}
