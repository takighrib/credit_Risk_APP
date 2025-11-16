    package com.bank.creditrisk.service;

    import com.bank.creditrisk.entity.NewsArticle;
    import com.bank.creditrisk.repository.NewsArticleRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.ai.document.Document;
    import org.springframework.ai.vectorstore.VectorStore;
    import org.springframework.stereotype.Service;

    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;

    @Slf4j
    @Service
    @RequiredArgsConstructor
    public class VectorStoreService {

        private final VectorStore vectorStore;
        private final NewsArticleRepository newsArticleRepository;

        /**
         * Indexer un article dans le Vector Store
         */
        public void indexArticle(NewsArticle article) {
            try {
                log.info("📥 Indexation de l'article ID: {} - {}", article.getId(), article.getTitle());

                // Construire le contenu à indexer (titre + contenu + résumé)
                String textContent = buildTextContent(article);

                // Créer les métadonnées
                Map<String, Object> metadata = buildMetadata(article);

                // Créer le document
                Document document = new Document(
                        article.getId().toString(),  // ID unique
                        textContent,                  // Contenu à vectoriser
                        metadata                      // Métadonnées
                );

                // Ajouter au Vector Store
                vectorStore.add(List.of(document));

                // Marquer comme indexé
                article.setIndexed(true);
                article.setVectorId(article.getId().toString());
                newsArticleRepository.save(article);

                log.info("✅ Article indexé avec succès - ID: {}", article.getId());

            } catch (Exception e) {
                log.error("❌ Erreur indexation article {}: {}", article.getId(), e.getMessage());
            }
        }

        /**
         * Indexer tous les articles traités mais non indexés
         */
        public int indexAllProcessedArticles() {
            List<NewsArticle> articles = newsArticleRepository.findByProcessedTrueAndIndexedFalse();
            log.info("📦 Indexation de {} articles non indexés", articles.size());

            int indexed = 0;
            for (NewsArticle article : articles) {
                indexArticle(article);
                indexed++;
            }

            log.info("✅ {} articles indexés dans le Vector Store", indexed);
            return indexed;
        }

        /**
         * Construire le contenu textuel à indexer
         */
        private String buildTextContent(NewsArticle article) {
            StringBuilder content = new StringBuilder();

            // Titre
            content.append("Titre: ").append(article.getTitle()).append("\n\n");

            // Pays
            if (article.getCountry() != null) {
                content.append("Pays: ").append(article.getCountry()).append("\n\n");
            }

            // Résumé LLM (en français)
            if (article.getLlmSummary() != null && !article.getLlmSummary().isEmpty()) {
                content.append("Analyse: ").append(article.getLlmSummary()).append("\n\n");
            }

            // Contenu original (si disponible)
            if (article.getContent() != null && !article.getContent().isEmpty()) {
                content.append("Contenu: ").append(article.getContent());
            }

            return content.toString();
        }

        /**
         * Construire les métadonnées pour la recherche
         */
        private Map<String, Object> buildMetadata(NewsArticle article) {
            Map<String, Object> metadata = new HashMap<>();

            metadata.put("articleId", article.getId());
            metadata.put("title", article.getTitle());
            metadata.put("country", article.getCountry() != null ? article.getCountry() : "Unknown");
            metadata.put("category", article.getCategory() != null ? article.getCategory().name() : "UNKNOWN");
            metadata.put("riskLevel", article.getRiskLevel() != null ? article.getRiskLevel().name() : "MOYEN");
            metadata.put("sourceName", article.getSourceName());
            metadata.put("sourceUrl", article.getSourceUrl());
            metadata.put("scrapedAt", article.getScrapedAt().toString());

            // Ajouter les indicateurs clés si disponibles
            if (article.getKeyIndicators() != null) {
                metadata.put("keyIndicators", article.getKeyIndicators());
            }

            return metadata;
        }

        /**
         * Rechercher des articles similaires
         */
        public List<Document> searchSimilarArticles(String query, int topK) {
            log.info("🔍 Recherche dans le Vector Store: '{}'", query);

            try {
                List<Document> results = vectorStore.similaritySearch(query);
                log.info("✅ {} résultats trouvés", results.size());
                return results;

            } catch (Exception e) {
                log.error("❌ Erreur recherche: {}", e.getMessage());
                return new ArrayList<>();
            }
        }

        /**
         * Supprimer tous les documents du Vector Store
         */
        public void clearVectorStore() {
            try {
                log.info("🗑️ Suppression de tous les documents du Vector Store...");

                // Récupérer tous les articles indexés
                List<NewsArticle> indexedArticles = newsArticleRepository.findAll().stream()
                        .filter(NewsArticle::isIndexed)
                        .toList();

                // Supprimer chaque document
                for (NewsArticle article : indexedArticles) {
                    if (article.getVectorId() != null) {
                        vectorStore.delete(List.of(article.getVectorId()));
                    }
                    article.setIndexed(false);
                    article.setVectorId(null);
                }

                newsArticleRepository.saveAll(indexedArticles);

                log.info("✅ Vector Store vidé");

            } catch (Exception e) {
                log.error("❌ Erreur suppression Vector Store: {}", e.getMessage());
            }
        }
    }