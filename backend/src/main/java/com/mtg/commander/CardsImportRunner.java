package com.mtg.commander;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CardsImportRunner implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(CardsImportRunner.class);
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("Cards Import Runner initialized");
        
        // This will be where we implement the actual import functionality
        logger.info("Ready to process card data from JSONL files");
    }
}