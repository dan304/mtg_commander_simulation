package com.mtg.commander.webapp;

import com.mtg.commander.model.AdminMessageTemplate;
import com.mtg.commander.repository.AdminMessageTemplateRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/message-templates")
public class AdminMessageTemplateController {
    private final AdminMessageTemplateRepository templates;

    public AdminMessageTemplateController(AdminMessageTemplateRepository templates) {
        this.templates = templates;
    }

    @GetMapping
    public List<AdminMessageTemplate> listTemplates() {
        return templates.findAllByOrderByIdAsc();
    }
}
