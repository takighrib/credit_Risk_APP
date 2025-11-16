package com.bank.creditrisk.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RAGChatbotService {

    private final ChatClient chatClient;
    private final VectorStoreService vectorStoreService;

    public String answerWithRAG(String question) {
        log.info("💬 Question posée: {}", question);

        try {
            // 1. Rechercher les documents pertinents
            List<Document> relevantDocs = vectorStoreService.searchSimilarArticles(question, 5);

            if (relevantDocs.isEmpty()) {
                return "❌ Aucune information pertinente trouvée dans ma base de données pour répondre à cette question. " +
                        "Veuillez reformuler ou poser une question sur un pays spécifique que nous surveillons.";
            }

            // 2. Construire le contexte
            String context = buildContext(relevantDocs);
            String countries = extractCountries(relevantDocs);

            // 3. Construire le prompt optimisé
            String prompt = buildOptimizedPrompt(question, context, countries);

            // 4. Obtenir la réponse du LLM
            String response = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            log.info("✅ Réponse générée ({} caractères)", response.length());
            return response;

        } catch (Exception e) {
            log.error("Erreur RAG chatbot: {}", e.getMessage());
            return "❌ Une erreur s'est produite lors de l'analyse de votre question. Veuillez réessayer.";
        }
    }

    private String buildOptimizedPrompt(String question, String context, String countries) {
        return String.format("""
                🏦 Tu es un analyste crédit senior dans une banque internationale, spécialisé dans l'évaluation du risque pays.
                Tu analyses des articles d'actualité économique et politique pour aider à prendre des décisions de crédit éclairées.
                
                📚 CONTEXTE - INFORMATIONS DISPONIBLES:
                %s
                
                🌍 PAYS CONCERNÉS PAR CETTE ANALYSE:
                %s
                
                ❓ QUESTION DU CLIENT:
                %s
                
                📋 INSTRUCTIONS POUR TA RÉPONSE:
                
                1. STRUCTURE DE LA RÉPONSE (OBLIGATOIRE):
                   • Commence par un résumé exécutif (2-3 lignes)
                   • Présente les FAITS clés issus du contexte
                   • Donne une ANALYSE des risques identifiés
                   • Conclus par une RECOMMANDATION bancaire claire
                
                2. RECOMMANDATIONS POSSIBLES (choisis UNE):
                   ✅ APPROUVER - Risque acceptable, crédit recommandé
                   ⚠️ APPROUVER AVEC CONDITIONS - Garanties/surveillance renforcées nécessaires
                   🔍 SURVEILLER - Situation à suivre de près avant décision
                   ⛔ REFUSER - Risque trop élevé, crédit non recommandé
                   ℹ️ INFORMATION INSUFFISANTE - Données manquantes pour décider
                
                3. RÈGLES STRICTES:
                   • Réponds UNIQUEMENT en français
                   • Base-toi EXCLUSIVEMENT sur le contexte fourni
                   • Cite les niveaux de risque mentionnés (TRES_FAIBLE, FAIBLE, MOYEN, ELEVE, TRES_ELEVE)
                   • Mentionne les sources (IMF, World Bank, Reuters, etc.)
                   • Si une info manque, DIS-LE CLAIREMENT (ne jamais inventer)
                   • Sois précis avec les chiffres mentionnés (PIB, inflation, dette, etc.)
                   • Adapte le niveau de détail à la question posée
                
                4. ÉLÉMENTS À INCLURE SI PERTINENT:
                   • Niveau de risque global du/des pays
                   • Indicateurs économiques clés (inflation, dette, croissance)
                   • Facteurs politiques/sécuritaires impactant le crédit
                   • Tendance récente (amélioration/dégradation)
                   • Comparaison avec d'autres pays si demandé
                   • Horizon temporel (court/moyen/long terme)
                
                5. FORMAT DE SORTIE:
                   Utilise des paragraphes clairs et aérés.
                   Utilise des émojis pour les points clés (📊 📈 📉 ⚠️ ✅ ❌).
                   Mets en gras les informations critiques.
                
                🎯 EXEMPLE DE BONNE RÉPONSE:
                
                📊 RÉSUMÉ EXÉCUTIF
                La Tunisie présente un risque ÉLEVÉ avec une inflation à 9,3%% et une dette publique à 88%% du PIB.
                
                📈 ANALYSE DES RISQUES
                • Économie: Croissance faible (1,8%%), inflation élevée (9,3%%)
                • Dette: 88%% du PIB, au-dessus du seuil de sécurité de 60%%
                • Politique: Stabilité fragile (score 45/100)
                • Réserves: Limitées à 8,2 milliards USD
                
                🎯 RECOMMANDATION BANCAIRE
                ⚠️ APPROUVER AVEC CONDITIONS
                
                Pour un crédit corporatif en Tunisie:
                - Exiger une garantie bancaire internationale (70%% minimum)
                - Limiter la durée à 24 mois maximum
                - Prévoir une clause de révision semestrielle
                - Majorer le taux d'intérêt de +2-3%% (prime de risque pays)
                - Surveiller mensuellement les indicateurs macro-économiques
                
                📎 Sources: IMF World Economic Outlook 2024, Reuters, Al Jazeera
                
                ---
                
                💬 MAINTENANT, RÉPONDS À LA QUESTION DU CLIENT:
                """,
                context,
                countries,
                question
        );
    }

    private String buildContext(List<Document> documents) {
        StringBuilder context = new StringBuilder();
        int index = 1;

        for (Document doc : documents) {
            context.append(String.format("\n📄 ARTICLE %d:\n", index));

            // Extraire les métadonnées
            String country = doc.getMetadata().getOrDefault("country", "Inconnu").toString();
            String category = doc.getMetadata().getOrDefault("category", "N/A").toString();
            String riskLevel = doc.getMetadata().getOrDefault("riskLevel", "N/A").toString();
            String source = doc.getMetadata().getOrDefault("sourceName", "N/A").toString();

            context.append(String.format("Pays: %s | Catégorie: %s | Niveau de risque: %s | Source: %s\n",
                    country, category, riskLevel, source));

            // Contenu de l'article (limité)
            String content = doc.getContent();
            if (content.length() > 800) {
                content = content.substring(0, 800) + "...";
            }
            context.append(content);
            context.append("\n");
            context.append("─".repeat(80));
            context.append("\n");

            index++;
        }

        return context.toString();
    }

    private String extractCountries(List<Document> documents) {
        return documents.stream()
                .map(doc -> doc.getMetadata().getOrDefault("country", "Inconnu").toString())
                .distinct()
                .filter(country -> !country.equals("Unknown") && !country.equals("Inconnu"))
                .collect(Collectors.joining(", "));
    }
}