package com.bank.creditrisk.controller;

import com.bank.creditrisk.config.ScrapingConfig;
import com.bank.creditrisk.service.ScrapingConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin/scraping")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})

@RequiredArgsConstructor
public class AdminController {

    private final ScrapingConfigurationService configService;

    /**
     * GET /api/admin/scraping/sources
     * Liste toutes les sources configurées
     */
    @GetMapping("/sources")
    public ResponseEntity<Map<String, ScrapingConfig.NewsSource>> getAllSources() {
        log.info("📋 GET /api/admin/scraping/sources");
        return ResponseEntity.ok(configService.getAllSources());
    }

    /**
     * GET /api/admin/scraping/sources/enabled
     * Liste uniquement les sources activées
     */
    @GetMapping("/sources/enabled")
    public ResponseEntity<List<ScrapingConfig.NewsSource>> getEnabledSources() {
        log.info("✅ GET /api/admin/scraping/sources/enabled");
        return ResponseEntity.ok(configService.getEnabledSources());
    }

    /**
     * GET /api/admin/scraping/sources/type/{type}
     * Filtre par type (NEWS, FINANCE, INSTITUTIONAL, FINTECH)
     */
    @GetMapping("/sources/type/{type}")
    public ResponseEntity<List<ScrapingConfig.NewsSource>> getSourcesByType(@PathVariable String type) {
        log.info("🔍 GET /api/admin/scraping/sources/type/{}", type);
        return ResponseEntity.ok(configService.getSourcesByType(type));
    }

    /**
     * GET /api/admin/scraping/sources/{key}
     * Récupère une source par sa clé (ex: "aljazeera")
     */
    @GetMapping("/sources/{key}")
    public ResponseEntity<?> getSourceByKey(@PathVariable String key) {
        log.info("🔍 GET /api/admin/scraping/sources/{}", key);
        return configService.getSourceByKey(key)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/admin/scraping/stats
     * Statistiques de configuration
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        log.info("📊 GET /api/admin/scraping/stats");
        return ResponseEntity.ok(configService.getConfigurationStats());
    }

    /**
     * GET /api/admin/scraping/config
     * Configuration globale
     */
    @GetMapping("/config")
    public ResponseEntity<ScrapingConfig> getGlobalConfig() {
        log.info("⚙️ GET /api/admin/scraping/config");
        return ResponseEntity.ok(configService.getGlobalConfig());
    }
}