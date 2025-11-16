package com.bank.creditrisk.service;

import com.bank.creditrisk.config.ScrapingConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScrapingConfigurationService {

    private final ScrapingConfig scrapingConfig;

    /**
     * Validation de la configuration au démarrage
     */
    @PostConstruct
    public void validateConfiguration() {
        log.info("🔍 Validation de la configuration du scraping...");

        if (scrapingConfig.getSources() == null || scrapingConfig.getSources().isEmpty()) {
            log.warn("⚠️ Aucune source de scraping configurée !");
            return;
        }

        int totalSources = scrapingConfig.getSources().size();
        int enabledSources = 0;
        int invalidSources = 0;

        for (Map.Entry<String, ScrapingConfig.NewsSource> entry : scrapingConfig.getSources().entrySet()) {
            String key = entry.getKey();
            ScrapingConfig.NewsSource source = entry.getValue();

            if (source.isEnabled()) {
                enabledSources++;

                // Validation des champs obligatoires
                if (source.getUrl() == null || source.getUrl().isEmpty()) {
                    log.error("❌ Source '{}' : URL manquante", key);
                    invalidSources++;
                }

                if (source.getName() == null || source.getName().isEmpty()) {
                    log.warn("⚠️ Source '{}' : Name manquant, utilisation de la clé", key);
                    source.setName(key);
                }

                if (!source.hasValidSelectors()) {
                    log.warn("⚠️ Source '{}' : Sélecteurs manquants ou invalides", source.getName());
                    invalidSources++;
                }
            }
        }

        log.info("✅ Configuration validée : {} sources totales, {} activées, {} invalides",
                totalSources, enabledSources, invalidSources);

        // Afficher les sources par priorité
        Map<Integer, Long> byPriority = getEnabledSources().stream()
                .collect(Collectors.groupingBy(
                        ScrapingConfig.NewsSource::getPriorityValue,
                        Collectors.counting()
                ));

        log.info("📊 Répartition par priorité : {}", byPriority);
    }

    /**
     * Récupère toutes les sources activées triées par priorité
     */
    public List<ScrapingConfig.NewsSource> getEnabledSources() {
        if (scrapingConfig.getSources() == null) {
            return Collections.emptyList();
        }

        return scrapingConfig.getSources().values().stream()
                .filter(ScrapingConfig.NewsSource::isEnabled)
                .filter(ScrapingConfig.NewsSource::hasValidSelectors)
                .sorted(Comparator.comparing(ScrapingConfig.NewsSource::getPriorityValue))
                .collect(Collectors.toList());
    }

    /**
     * Récupère les sources par type
     */
    public List<ScrapingConfig.NewsSource> getSourcesByType(String type) {
        if (scrapingConfig.getSources() == null) {
            return Collections.emptyList();
        }

        return scrapingConfig.getSources().values().stream()
                .filter(ScrapingConfig.NewsSource::isEnabled)
                .filter(s -> type.equalsIgnoreCase(s.getType()))
                .sorted(Comparator.comparing(ScrapingConfig.NewsSource::getPriorityValue))
                .collect(Collectors.toList());
    }

    /**
     * Récupère une source par son nom (clé dans properties)
     */
    public Optional<ScrapingConfig.NewsSource> getSourceByKey(String key) {
        if (scrapingConfig.getSources() == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(scrapingConfig.getSources().get(key));
    }

    /**
     * Récupère une source par son nom (champ name)
     */
    public Optional<ScrapingConfig.NewsSource> getSourceByName(String name) {
        if (scrapingConfig.getSources() == null) {
            return Optional.empty();
        }

        return scrapingConfig.getSources().values().stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Statistiques de configuration
     */
    public Map<String, Object> getConfigurationStats() {
        Map<String, Object> stats = new HashMap<>();

        if (scrapingConfig.getSources() == null) {
            stats.put("totalSources", 0);
            stats.put("enabledSources", 0);
            return stats;
        }

        List<ScrapingConfig.NewsSource> enabled = getEnabledSources();

        stats.put("totalSources", scrapingConfig.getSources().size());
        stats.put("enabledSources", enabled.size());
        stats.put("disabledSources", scrapingConfig.getSources().size() - enabled.size());

        // Répartition par type
        Map<String, Long> byType = enabled.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getType() != null ? s.getType() : "UNKNOWN",
                        Collectors.counting()
                ));
        stats.put("byType", byType);

        // Répartition par priorité
        Map<String, Long> byPriority = enabled.stream()
                .collect(Collectors.groupingBy(
                        s -> {
                            int p = s.getPriorityValue();
                            return p == 1 ? "HIGH" : p == 2 ? "MEDIUM" : "LOW";
                        },
                        Collectors.counting()
                ));
        stats.put("byPriority", byPriority);

        return stats;
    }

    /**
     * Liste de toutes les sources (pour admin)
     */
    public Map<String, ScrapingConfig.NewsSource> getAllSources() {
        return scrapingConfig.getSources() != null ?
                scrapingConfig.getSources() :
                Collections.emptyMap();
    }

    /**
     * Récupère la configuration globale
     */
    public ScrapingConfig getGlobalConfig() {
        return scrapingConfig;
    }
}