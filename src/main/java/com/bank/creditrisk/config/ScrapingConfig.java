package com.bank.creditrisk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.scraping")
public class ScrapingConfig {

    private boolean enabled = true;
    private int maxConcurrentRequests = 3;
    private long delayBetweenRequests = 2000; // ms
    private String userAgent = "CreditRiskAnalyzer/1.0";
    private int timeout = 30000; // ms
    private int maxArticlesPerSource = 100; // Défaut global

    private Map<String, NewsSource> sources;

    @Data
    public static class NewsSource {
        // Champs de base
        private String name;
        private String url;
        private String type; // NEWS, FINANCE, INSTITUTIONAL, FINTECH
        private boolean enabled = true;

        // Champs optionnels avec valeurs par défaut
        private Integer priority; // 1=HIGH, 2=MEDIUM, 3=LOW
        private Integer timeout; // Timeout spécifique en ms
        private Integer maxArticles; // Max articles pour cette source

        // Sélecteurs CSS
        private Selectors selectors;

        @Data
        public static class Selectors {
            private String link;        // Sélecteur pour les liens d'articles
            private String content;     // Sélecteur pour le contenu
            private String date;        // Sélecteur pour la date
            private String title;       // Sélecteur pour le titre
        }

        // Méthodes utilitaires
        public int getPriorityValue() {
            return priority != null ? priority : 2; // Défaut MEDIUM
        }

        public int getTimeoutValue(int defaultTimeout) {
            return timeout != null ? timeout : defaultTimeout;
        }

        public int getMaxArticlesValue(int defaultMax) {
            return maxArticles != null ? maxArticles : defaultMax;
        }

        public boolean hasValidSelectors() {
            return selectors != null &&
                    selectors.getLink() != null &&
                    !selectors.getLink().isEmpty();
        }
    }
}