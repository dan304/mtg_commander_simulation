package com.mtg.commander;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import com.mtg.commander.service.PlayerService;

@SpringBootApplication(scanBasePackages = {"com.mtg.commander.webapp", "com.mtg.commander.service",
        "com.mtg.commander.config"})
@EntityScan(basePackages = {"com.mtg.commander.model"})
@EnableJpaRepositories(basePackages = {"com.mtg.commander.repository"})
public class CommanderSimulatorApplication extends SpringBootServletInitializer implements CommandLineRunner {
    private final PlayerService playerService;

    public CommanderSimulatorApplication(PlayerService playerService) {
        this.playerService = playerService;
    }
    
    public static void main(String[] args) {
        SpringApplication.run(CommanderSimulatorApplication.class, args);
    }
    
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(CommanderSimulatorApplication.class);
    }
    
    @Override
    public void run(String... args) throws Exception {
        playerService.ensureSaveSlots();
    }
}