package com.mtg.commander.webapp;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {
    @GetMapping({"/cmdgame", "/database-overview", "/deckassignment", "/cardAreaPreview",
            "/activeGameAdministration", "/endpoints-overview"})
    public String frontend() {
        return "forward:/index.html";
    }
}
