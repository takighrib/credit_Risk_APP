package com.bank.creditrisk.controller;

import com.bank.creditrisk.entity.NewsArticle;
import com.bank.creditrisk.repository.NewsArticleRepository;
import com.bank.creditrisk.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/scraping")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ScrapingTestController {

    private final SeleniumScrapingService seleniumScrapingService;
    private final ArticleClassificationService classificationService;
    private final NewsArticleRepository newsArticleRepository;
    private final VectorStoreService vectorStoreService;
    private final RAGChatbotService ragChatbotService;
    private final EntityExtractionService entityExtractionService; // ✅ AJOUTER


    /**
     * Scraping avec Selenium (contenu complet)
     * GET http://localhost:8080/api/scraping/test-selenium
     */
    @GetMapping("/test-selenium")
    public ResponseEntity<?> testSeleniumScraping() {
        try {
            log.info("🚀 Début du scraping avec Selenium...");

            List<NewsArticle> articles = seleniumScrapingService.scrapeRecentBankingNews();

            int savedCount = 0;
            int skippedCount = 0;

            for (NewsArticle article : articles) {
                // ✅ Vérifier si l'URL existe déjà
                Optional<NewsArticle> existing = newsArticleRepository.findBySourceUrl(article.getSourceUrl());

                if (existing.isEmpty()) {
                    newsArticleRepository.save(article);
                    savedCount++;
                } else {
                    skippedCount++;
                }
            }

            long totalInDb = newsArticleRepository.count();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "articlesScraped", articles.size(),
                    "articlesCreated", savedCount,
                    "articlesSkipped", skippedCount,
                    "totalInDatabase", totalInDb,
                    "message", String.format("✅ %d nouveaux articles, %d doublons ignorés (Total: %d)",
                            savedCount, skippedCount, totalInDb)
            ));

        } catch (Exception e) {
            log.error("Erreur Selenium", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
    /**
     * Pipeline complet : Scrape + Classify
     * GET http://localhost:8080/api/scraping/pipeline-full
     */
    @GetMapping("/pipeline-full")
    public ResponseEntity<?> fullPipeline() {
        try {
            log.info("🚀 Pipeline complet : Scraping + Classification + Enrichissement");

            List<NewsArticle> articles = seleniumScrapingService.scrapeRecentBankingNews();
            log.info("📰 {} articles scrapés", articles.size());

            int processedCount = 0;

            for (NewsArticle article : articles) {
                Optional<NewsArticle> existing = newsArticleRepository.findBySourceUrl(article.getSourceUrl());

                if (existing.isEmpty()) {
                    // Sauvegarder
                    article = newsArticleRepository.save(article);

                    // ✅ 1. Classifier avec LLM
                    classificationService.classifyArticle(article);

                    // ✅ 2. Enrichir avec métadonnées
                    entityExtractionService.enrichArticle(article);

                    // Sauvegarder les enrichissements
                    newsArticleRepository.save(article);

                    processedCount++;

                    if (processedCount >= 50) {
                        log.info("⚠️ Limite de 50 articles atteinte");
                        break;
                    }
                }
            }

            long totalInDb = newsArticleRepository.count();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "articlesScraped", articles.size(),
                    "articlesProcessed", processedCount,
                    "totalInDatabase", totalInDb,
                    "message", String.format("✅ %d articles traités et enrichis", processedCount)
            ));

        } catch (Exception e) {
            log.error("Erreur pipeline", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Classifier un article par son ID
     * GET http://localhost:8080/api/scraping/test-classify?id=1
     */
    @GetMapping("/test-classify")
    public ResponseEntity<?> testClassification(@RequestParam Long id) {
        try {
            NewsArticle article = newsArticleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Article non trouvé"));

            log.info("🤖 Classification de l'article ID: {}", id);

            classificationService.classifyArticle(article);
            newsArticleRepository.save(article);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "article", Map.of(
                            "id", article.getId(),
                            "title", article.getTitle(),
                            "country", article.getCountry(),
                            "category", article.getCategory(),
                            "riskLevel", article.getRiskLevel(),
                            "summary", article.getLlmSummary()
                    )
            ));

        } catch (Exception e) {
            log.error("Erreur classification", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Classifier tous les articles non traités
     * POST http://localhost:8080/api/scraping/classify-all
     */
    @PostMapping("/classify-all")
    public ResponseEntity<?> classifyAllPending() {
        try {
            List<NewsArticle> articles = newsArticleRepository.findByProcessedFalse();
            log.info("🤖 Classification de {} articles en attente", articles.size());

            int count = 0;
            for (NewsArticle article : articles) {
                classificationService.classifyArticle(article);
                newsArticleRepository.save(article);
                count++;

                if (count >= 20) {
                    log.info("⚠️ Limite de 20 articles atteinte");
                    break;
                }
            }

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "classified", count,
                    "message", String.format("✅ %d articles classifiés", count)
            ));

        } catch (Exception e) {
            log.error("Erreur", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Voir tous les articles
     * GET http://localhost:8080/api/scraping/articles
     */
    @GetMapping("/articles")
    public ResponseEntity<?> getAllArticles() {
        List<NewsArticle> articles = newsArticleRepository.findAll();
        return ResponseEntity.ok(Map.of(
                "total", articles.size(),
                "articles", articles
        ));
    }

    /**
     * Voir les articles non traités
     * GET http://localhost:8080/api/scraping/articles/pending
     */
    @GetMapping("/articles/pending")
    public ResponseEntity<?> getPendingArticles() {
        List<NewsArticle> articles = newsArticleRepository.findByProcessedFalse();
        return ResponseEntity.ok(Map.of(
                "total", articles.size(),
                "articles", articles
        ));
    }

    /**
     * Statistiques
     * GET http://localhost:8080/api/scraping/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        long total = newsArticleRepository.count();
        List<NewsArticle> pendingArticles = newsArticleRepository.findByProcessedFalse();
        long pending = pendingArticles.size();
        long processed = total - pending;

        return ResponseEntity.ok(Map.of(
                "totalArticles", total,
                "processed", processed,
                "pending", pending,
                "byCountry", newsArticleRepository.countByCountry()
        ));
    }

    /**
     * Supprimer tous les articles
     * DELETE http://localhost:8080/api/scraping/articles
     */
//    @DeleteMapping("/articles")
//    public ResponseEntity<?> deleteAllArticles() {
//        long count = newsArticleRepository.count();
//        newsArticleRepository.deleteAll();
//
//        return ResponseEntity.ok(Map.of(
//                "status", "success",
//                "deletedCount", count,
//                "message", String.format("✅ %d articles supprimés", count)
//        ));
//    }

    /**
     * Indexer tous les articles traités
     * POST http://localhost:8080/api/scraping/index-all
     */
    @PostMapping("/index-all")
    public ResponseEntity<?> indexAllArticles() {
        try {
            log.info("📦 Indexation des articles dans le Vector Store...");

            int indexed = vectorStoreService.indexAllProcessedArticles();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "articlesIndexed", indexed,
                    "message", String.format("✅ %d articles indexés dans le Vector Store", indexed)
            ));

        } catch (Exception e) {
            log.error("Erreur indexation", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Rechercher des articles similaires
     * GET http://localhost:8080/api/scraping/search?query=Tunisie
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchArticles(@RequestParam String query) {
        try {
            List<org.springframework.ai.document.Document> results =
                    vectorStoreService.searchSimilarArticles(query, 5);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "query", query,
                    "resultsCount", results.size(),
                    "results", results.stream().map(doc -> Map.of(
                            "content", doc.getContent().substring(0, Math.min(200, doc.getContent().length())) + "...",
                            "metadata", doc.getMetadata()
                    )).toList()
            ));

        } catch (Exception e) {
            log.error("Erreur recherche", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Chatbot RAG
     * POST http://localhost:8080/api/scraping/chat
     * Body: { "question": "Quelle est la situation en Tunisie ?" }
     */
    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> request) {
        try {
            String question = request.get("question");

            if (question == null || question.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "Question manquante"
                ));
            }

            log.info("💬 Question chatbot: {}", question);

            String answer = ragChatbotService.answerWithRAG(question);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "question", question,
                    "answer", answer
            ));

        } catch (Exception e) {
            log.error("Erreur chatbot", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Vider le Vector Store
     * DELETE http://localhost:8080/api/scraping/vector-store
     */
    @DeleteMapping("/vector-store")
    public ResponseEntity<?> clearVectorStore() {
        try {
            vectorStoreService.clearVectorStore();

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "✅ Vector Store vidé"
            ));

        } catch (Exception e) {
            log.error("Erreur", e);
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}