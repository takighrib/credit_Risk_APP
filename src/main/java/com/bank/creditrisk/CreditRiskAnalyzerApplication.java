package com.bank.creditrisk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // Pour les tâches planifiées (scraping)
public class CreditRiskAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CreditRiskAnalyzerApplication.class, args);
    }
}