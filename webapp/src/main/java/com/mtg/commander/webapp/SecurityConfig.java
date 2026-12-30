package com.mtg.commander.webapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Three separate trust zones: /api/admin/** needs a human session plus a CSRF token, own-private AI
 * routes authenticate with X-Api-Key inside the controller, and public game reads need nothing.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private static final String ADMIN_PATH = "/api/admin/";
    private static final String LOGIN_PATH = "/api/admin/login";
    private static final String ORCHESTRATOR_PATH = "/api/orchestrator/";
    private static final String ACTIONS_PATH = "/api/actions/";
    private static final String PLAYER_DECISIONS_PATH = "/api/player/decisions";
    private static final String PLAYER_SCRY_PATH = "/api/player/scry";
    private static final String PLAYER_SURVEIL_PATH = "/api/player/surveil";
    private static final String PLAYER_DISCARDS_PATH = "/api/player/discards";
    private static final String PLAYER_INTERACTIONS_PATH = "/api/player/interactions";
    private static final String PLAYER_DRAW_ACTIONS_PATH = "/api/player/draw-actions";
    private static final String PLAYER_LIFE_ACTIONS_PATH = "/api/player/life-actions";
    private static final String PLAYER_COUNTER_ACTIONS_PATH = "/api/player/counter-actions";
    private static final String PLAYER_COMBAT_PATH = "/api/player/combat";
    private static final String PLAYER_MESSAGES_PATH = "/api/player/messages";
    private static final String PLAYER_SEARCH_ACTIONS_PATH = "/api/player/search-actions";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.human-origins:http://localhost:4201,http://localhost:8082}") String origins) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Apply CORS to all API endpoints, not just admin routes
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                // Legacy human UI routes outside /api/admin are unchanged; the login itself has no session yet.
                .requireCsrfProtectionMatcher(request ->
                        (request.getRequestURI().startsWith(ADMIN_PATH)
                                || request.getRequestURI().startsWith(ORCHESTRATOR_PATH)
                                || request.getRequestURI().startsWith(ACTIONS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_DECISIONS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_SCRY_PATH)
                                || request.getRequestURI().startsWith(PLAYER_SURVEIL_PATH)
                                || request.getRequestURI().startsWith(PLAYER_DISCARDS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_MESSAGES_PATH)
                                || request.getRequestURI().startsWith(PLAYER_DRAW_ACTIONS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_LIFE_ACTIONS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_COUNTER_ACTIONS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_COMBAT_PATH)
                                || request.getRequestURI().startsWith(PLAYER_SEARCH_ACTIONS_PATH)
                                || request.getRequestURI().startsWith(PLAYER_INTERACTIONS_PATH))
                                && !request.getRequestURI().equals(LOGIN_PATH)
                                && !HttpMethod.GET.matches(request.getMethod())
                                && !HttpMethod.HEAD.matches(request.getMethod())
                                && !HttpMethod.OPTIONS.matches(request.getMethod())))
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers(HttpMethod.OPTIONS, "/api/admin/**", "/api/orchestrator/**", "/api/actions/**").permitAll()
                .requestMatchers(LOGIN_PATH).permitAll()
                .requestMatchers("/api/admin/**", "/api/orchestrator/**", "/api/actions/**").hasRole("HUMAN")
                .anyRequest().permitAll()
            );
        return http.build();
    }
}
