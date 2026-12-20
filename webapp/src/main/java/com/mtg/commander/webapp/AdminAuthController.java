package com.mtg.commander.webapp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/** Human login for /api/admin/**. The session cookie is the human identity; API keys never grant it. */
@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {
    public static final String HUMAN_ROLE = "ROLE_HUMAN";
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminAuthController.class);
    private static final int MAX_FAILURES = 5;
    private static final Duration LOCKOUT = Duration.ofMinutes(1);

    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();
    private final SecurityContextHolderStrategy contextStrategy = SecurityContextHolder.getContextHolderStrategy();
    private final byte[] passwordDigest;
    private final Clock clock;
    private int failures;
    private Instant lockedUntil = Instant.MIN;

    public AdminAuthController(@Value("${app.admin.password:}") String configuredPassword, Clock clock) {
        String password = configuredPassword;
        if (password == null || password.isBlank()) {
            byte[] random = new byte[18];
            new SecureRandom().nextBytes(random);
            password = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
            LOGGER.warn("app.admin.password is not set; the human admin password for this run is: {}", password);
        }
        this.passwordDigest = digest(password);
        this.clock = clock;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpServletRequest request,
                                     HttpServletResponse response, CsrfToken csrfToken) {
        String attempt = body == null ? null : body.get("password");
        if (!verify(attempt)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
        }
        request.getSession(true);
        request.changeSessionId();
        request.getSession().removeAttribute(AdminControlController.SKIP_APPROVAL);
        SecurityContext context = contextStrategy.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "human", null, List.of(new SimpleGrantedAuthority(HUMAN_ROLE))));
        contextStrategy.setContext(context);
        contextRepository.saveContext(context, request, response);
        csrfToken.getToken(); // forces the XSRF-TOKEN cookie to be issued
        return Map.of("authenticated", true);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        SecurityContextHolder.clearContext();
        return Map.of("authenticated", false);
    }

    @GetMapping("/session")
    public Map<String, Object> session(CsrfToken csrfToken) {
        csrfToken.getToken();
        return Map.of("authenticated", true);
    }

    private synchronized boolean verify(String attempt) {
        Instant now = clock.instant();
        if (now.isBefore(lockedUntil)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many failed attempts.");
        }
        boolean valid = attempt != null && MessageDigest.isEqual(passwordDigest, digest(attempt));
        if (valid) {
            failures = 0;
        } else if (++failures >= MAX_FAILURES) {
            failures = 0;
            lockedUntil = now.plus(LOCKOUT);
        }
        return valid;
    }

    private static byte[] digest(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

}
