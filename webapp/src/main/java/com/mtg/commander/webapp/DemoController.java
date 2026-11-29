package com.mtg.commander.webapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class DemoController {
    private final String version;

    public DemoController(@Value("${app.version:0.8.2}") String version) {
        this.version = version;
    }
    
    @GetMapping("/api/demo")
    public String demo() {
        return "API is working! This is a demo endpoint.";
    }

    @GetMapping("/api/version")
    public Map<String, String> version() {
        return Map.of("version", version);
    }
}