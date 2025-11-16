package com.bank.creditrisk.service;

import com.bank.creditrisk.entity.NewsArticle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntityExtractionService {

    private final ChatClient chatClient;

    /**
     * Enrichit l'article avec des métadonnées supplémentaires
     */
    public void enrichArticle(NewsArticle article) {
        try {
            // 1. Extraire le sentiment
            article.setSentiment(extractSentiment(article));

            // 2. Extraire les entités clés
            article.setKeyEntities(extractKeyEntities(article));

            // 3. Extraire les pays connexes
            article.setRelatedCountries(extractRelatedCountries(article));

            // 4. Calculer la pertinence pour l'analyse crédit
            article.setRelevanceScore(calculateRelevanceScore(article));

            // 5. Déterminer si alerte nécessaire
            article.setRequiresAlert(requiresUrgentAlert(article));

            // 6. Détecter si breaking news
            article.setIsBreakingNews(isBreakingNews(article));

            log.info("✅ Article enrichi: {} entités, sentiment: {}, pertinence: {}",
                    article.getKeyEntities() != null ? article.getKeyEntities().split(",").length : 0,
                    article.getSentiment(),
                    article.getRelevanceScore());

        } catch (Exception e) {
            log.error("Erreur enrichissement article: {}", e.getMessage());
        }
    }

    private String extractSentiment(NewsArticle article) {
        String text = article.getTitle() + " " + article.getContent();
        String lowerText = text.toLowerCase();

        // Mots-clés négatifs
        String[] negativeKeywords = {
                "crisis", "collapse", "default", "bankruptcy", "recession", "inflation",
                "unemployment", "decline", "deteriorat", "worsen", "threat", "risk",
                "unstable", "violence", "conflict", "sanction", "embargo", "corrupt"
        };

        // Mots-clés positifs
        String[] positiveKeywords = {
                "growth", "improve", "stabili", "recover", "success", "increase",
                "profit", "surplus", "boom", "prosperi", "strengthen", "develop",
                "innovation", "investment", "opportunity", "reform"
        };

        int negativeCount = 0;
        int positiveCount = 0;

        for (String keyword : negativeKeywords) {
            if (lowerText.contains(keyword)) negativeCount++;
        }

        for (String keyword : positiveKeywords) {
            if (lowerText.contains(keyword)) positiveCount++;
        }

        if (negativeCount > positiveCount + 2) return "NEGATIVE";
        if (positiveCount > negativeCount + 2) return "POSITIVE";
        return "NEUTRAL";
    }

    private String extractKeyEntities(NewsArticle article) {
        String content = article.getTitle() + " " + article.getContent();

        // Banques centrales et institutions
        List<String> entities = Arrays.asList(
                "Central Bank", "IMF", "World Bank", "European Central Bank", "Federal Reserve",
                "Treasury", "Ministry of Finance", "Government", "Parliament",
                "Moody's", "S&P", "Fitch", "Rating Agency"
        );

        List<String> found = entities.stream()
                .filter(entity -> content.toLowerCase().contains(entity.toLowerCase()))
                .collect(Collectors.toList());

        // Extraire aussi les montants et pourcentages
        Pattern amountPattern = Pattern.compile("\\$[0-9,.]+ (billion|million|trillion)|[0-9.]+%");
        Matcher matcher = amountPattern.matcher(content);
        while (matcher.find() && found.size() < 10) {
            found.add(matcher.group());
        }

        return found.isEmpty() ? null : String.join(", ", found);
    }

    private String extractRelatedCountries(NewsArticle article) {
        String content = article.getTitle() + " " + article.getContent();
        String lowerContent = content.toLowerCase();

        List<String> countries = Arrays.asList(
                "USA", "China", "Germany", "France", "UK", "Japan", "India", "Brazil",
                "Russia", "Saudi Arabia", "UAE", "Turkey", "Egypt", "Morocco",
                "Tunisia", "Algeria", "Libya", "Lebanon", "Syria", "Iraq", "Iran"
        );

        List<String> found = countries.stream()
                .filter(country -> !country.equals(article.getCountry()))
                .filter(country -> lowerContent.contains(country.toLowerCase()))
                .limit(5)
                .collect(Collectors.toList());

        return found.isEmpty() ? null : String.join(", ", found);
    }

    private Integer calculateRelevanceScore(NewsArticle article) {
        int score = 50; // Base score

        // +20 si catégorie bancaire/économique critique
        if (article.getCategory() != null) {
            switch (article.getCategory()) {
                case BANKING_SECTOR, DEBT_LEVEL, ECONOMIC_STABILITY, CURRENCY_STABILITY:
                    score += 20;
                    break;
                case INFLATION, UNEMPLOYMENT:
                    score += 15;
                    break;
                case POLITICAL_STABILITY, CORRUPTION:
                    score += 10;
                    break;
                default:
                    score += 5;
            }
        }

        // +15 si risque élevé
        if (article.getRiskLevel() != null) {
            switch (article.getRiskLevel()) {
                case TRES_ELEVE:
                    score += 15;
                    break;
                case ELEVE:
                    score += 10;
                    break;
                case MOYEN:
                    score += 5;
                    break;
                default:
                    break;
            }
        }

        // +10 si entités bancaires mentionnées
        if (article.getKeyEntities() != null &&
                (article.getKeyEntities().toLowerCase().contains("bank") ||
                        article.getKeyEntities().toLowerCase().contains("imf"))) {
            score += 10;
        }

        // +5 si montants chiffrés présents
        if (article.getKeyIndicators() != null && !article.getKeyIndicators().isEmpty()) {
            score += 5;
        }

        return Math.min(100, score);
    }

    private Boolean requiresUrgentAlert(NewsArticle article) {
        // Alerte si risque TRES_ELEVE
        if (article.getRiskLevel() == com.bank.creditrisk.entity.RiskLevel.TRES_ELEVE) {
            return true;
        }

        // Alerte si mots-clés critiques
        String content = (article.getTitle() + " " + article.getContent()).toLowerCase();
        String[] criticalKeywords = {
                "default", "bankruptcy", "collapse", "crisis", "emergency",
                "sanction", "war", "coup", "revolution"
        };

        for (String keyword : criticalKeywords) {
            if (content.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    private Boolean isBreakingNews(NewsArticle article) {
        String title = article.getTitle().toLowerCase();
        String[] breakingIndicators = {
                "breaking", "urgent", "just in", "live", "now", "alert",
                "announced", "today", "this morning", "hours ago"
        };

        for (String indicator : breakingIndicators) {
            if (title.contains(indicator)) {
                return true;
            }
        }

        // Article publié il y a moins de 6 heures
        if (article.getPublishedAt() != null) {
            long hoursAgo = java.time.Duration.between(
                    article.getPublishedAt(),
                    java.time.LocalDateTime.now()
            ).toHours();
            return hoursAgo < 6;
        }

        return false;
    }
}