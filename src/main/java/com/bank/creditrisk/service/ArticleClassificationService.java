package com.bank.creditrisk.service;

import com.bank.creditrisk.entity.DataCategory;
import com.bank.creditrisk.entity.NewsArticle;
import com.bank.creditrisk.entity.RiskLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleClassificationService {

    private final ChatClient chatClient;

    public void classifyArticle(NewsArticle article) {
        log.info("🔍 Classification de l'article: {}", article.getTitle());

        try {
            // ✅ PROMPT AMÉLIORÉ avec contexte bancaire
            String prompt = buildEnhancedPrompt(article);

            String response = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            log.debug("📥 Réponse LLM: {}", response);

            // Parser la réponse structurée
            parseAndUpdateArticle(article, response);

            article.setProcessed(true);
            article.setAnalyzedAt(LocalDateTime.now());

            log.info("✅ Article classifié: {} - Risque: {}",
                    article.getCategory(), article.getRiskLevel());

        } catch (Exception e) {
            log.error("❌ Erreur classification article {}: {}", article.getId(), e.getMessage());
            article.setProcessed(false);
        }
    }

    private String buildEnhancedPrompt(NewsArticle article) {
        return String.format("""
                Tu es un analyste expert en risque pays pour une banque internationale. 
                Analyse cet article et fournis une évaluation structurée pour les décisions de crédit.
                
                📰 ARTICLE À ANALYSER:
                Titre: %s
                Pays: %s
                Source: %s
                Contenu: %s
                
                📊 TÂCHE:
                Fournis une analyse structurée au format suivant (RESPECTE EXACTEMENT CE FORMAT):
                
                CATEGORIE: [choisis UNE seule parmi: ECONOMIC_STABILITY, INFLATION, UNEMPLOYMENT, POLITICAL_STABILITY, SECURITY, CURRENCY_STABILITY, DEBT_LEVEL, BANKING_SECTOR, CORRUPTION, NATURAL_DISASTERS, SOCIAL_UNREST, INTERNATIONAL_RELATIONS, UNKNOWN]
                
                RISQUE: [choisis UN seul parmi: TRES_FAIBLE, FAIBLE, MOYEN, ELEVE, TRES_ELEVE]
                
                RESUME: [résumé en 2-3 phrases des faits clés et leur impact économique/financier]
                
                INDICATEURS: [liste 3-5 indicateurs chiffrés mentionnés: PIB, taux, montants, etc.]
                
                IMPACT_CREDIT: [en 2 phrases: comment cela affecte les décisions de prêt et le risque de défaut]
                
                RECOMMANDATION: [ACTION CONCRÈTE: APPROUVER / SURVEILLER / PRUDENCE / REFUSER + justification courte]
                
                HORIZON: [COURT_TERME (0-6 mois) / MOYEN_TERME (6-24 mois) / LONG_TERME (>24 mois)]
                
                CONFIANCE: [score 0-100 de confiance dans cette analyse]
                
                ⚠️ CONTEXTE IMPORTANT:
                - Focus sur l'impact pour les banques et le risque de crédit
                - Sois factuel et base-toi uniquement sur l'article
                - Si l'article ne mentionne pas de chiffres, indique "Non précisé"
                - Considère l'effet sur la capacité de remboursement des emprunteurs
                """,
                article.getTitle(),
                article.getCountry(),
                article.getSourceName(),
                truncateContent(article.getContent(), 3000)
        );
    }

    private void parseAndUpdateArticle(NewsArticle article, String response) {
        try {
            // Extraire CATEGORIE
            String category = extractField(response, "CATEGORIE:");
            if (category != null && !category.isEmpty()) {
                try {
                    article.setCategory(DataCategory.valueOf(category.trim()));
                } catch (IllegalArgumentException e) {
                    log.warn("Catégorie invalide: {}, utilisation UNKNOWN", category);
                    article.setCategory(DataCategory.UNKNOWN);
                }
            }

            // Extraire RISQUE
            String risk = extractField(response, "RISQUE:");
            if (risk != null && !risk.isEmpty()) {
                try {
                    article.setRiskLevel(RiskLevel.valueOf(risk.trim()));
                } catch (IllegalArgumentException e) {
                    log.warn("Niveau de risque invalide: {}, utilisation MOYEN", risk);
                    article.setRiskLevel(RiskLevel.MOYEN);
                }
            }

            // Extraire RESUME
            String resume = extractField(response, "RESUME:");
            if (resume != null && !resume.isEmpty()) {
                article.setLlmSummary(resume.trim());
            }

            // Extraire INDICATEURS
            String indicateurs = extractField(response, "INDICATEURS:");
            if (indicateurs != null && !indicateurs.isEmpty()) {
                article.setKeyIndicators(indicateurs.trim());
            }

            // ✅ NOUVEAUX CHAMPS - Extraire IMPACT_CREDIT
            String impactCredit = extractField(response, "IMPACT_CREDIT:");
            if (impactCredit != null && !impactCredit.isEmpty()) {
                // Stocker dans un champ existant ou créer un nouveau
                String fullSummary = article.getLlmSummary() + "\n\nImpact crédit: " + impactCredit.trim();
                article.setLlmSummary(fullSummary);
            }

            // ✅ Extraire RECOMMANDATION
            String recommandation = extractField(response, "RECOMMANDATION:");
            if (recommandation != null && !recommandation.isEmpty()) {
                String indicators = article.getKeyIndicators() != null ? article.getKeyIndicators() : "";
                article.setKeyIndicators(indicators + "\nRecommandation: " + recommandation.trim());
            }

            // ✅ Extraire HORIZON
            String horizon = extractField(response, "HORIZON:");
            if (horizon != null && !horizon.isEmpty()) {
                String indicators = article.getKeyIndicators() != null ? article.getKeyIndicators() : "";
                article.setKeyIndicators(indicators + "\nHorizon: " + horizon.trim());
            }

            // ✅ Extraire CONFIANCE
            String confiance = extractField(response, "CONFIANCE:");
            if (confiance != null && !confiance.isEmpty()) {
                String indicators = article.getKeyIndicators() != null ? article.getKeyIndicators() : "";
                article.setKeyIndicators(indicators + "\nConfiance: " + confiance.trim() + "%");
            }

        } catch (Exception e) {
            log.error("Erreur parsing réponse LLM: {}", e.getMessage());
            article.setCategory(DataCategory.UNKNOWN);
            article.setRiskLevel(RiskLevel.MOYEN);
        }
    }

    private String extractField(String response, String fieldName) {
        try {
            int startIndex = response.indexOf(fieldName);
            if (startIndex == -1) return null;

            startIndex += fieldName.length();

            // Trouver la fin (prochaine ligne avec un champ en majuscules ou fin de texte)
            int endIndex = response.length();
            String[] nextFields = {"CATEGORIE:", "RISQUE:", "RESUME:", "INDICATEURS:",
                    "IMPACT_CREDIT:", "RECOMMANDATION:", "HORIZON:", "CONFIANCE:"};

            for (String nextField : nextFields) {
                int nextIndex = response.indexOf(nextField, startIndex);
                if (nextIndex != -1 && nextIndex < endIndex) {
                    endIndex = nextIndex;
                }
            }

            String value = response.substring(startIndex, endIndex).trim();

            // Nettoyer les sauts de ligne multiples
            value = value.replaceAll("\n+", " ").trim();

            return value;
        } catch (Exception e) {
            log.warn("Erreur extraction champ {}: {}", fieldName, e.getMessage());
            return null;
        }
    }

    private String truncateContent(String content, int maxLength) {
        if (content == null) return "";
        if (content.length() <= maxLength) return content;
        return content.substring(0, maxLength) + "...";
    }
}