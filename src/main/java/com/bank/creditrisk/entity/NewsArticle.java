package com.bank.creditrisk.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "news_articles", indexes = {
        @Index(name = "idx_country_risk", columnList = "country, risk_level"),
        @Index(name = "idx_analyzed_at", columnList = "analyzed_at"),
        @Index(name = "idx_processed", columnList = "processed")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewsArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500, nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 1000, unique = true, nullable = false)
    private String sourceUrl;

    @Column(length = 100)
    private String sourceName;

    @Column(length = 100)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private DataCategory category;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private RiskLevel riskLevel;

    @Column(columnDefinition = "TEXT")
    private String llmSummary;

    @Column(columnDefinition = "TEXT")
    private String keyIndicators;

    private LocalDateTime scrapedAt;
    private LocalDateTime analyzedAt;
    private LocalDateTime publishedAt;

    private boolean processed = false;
    private boolean indexed = false;

    @Column(length = 100)
    private String vectorId;

    // ✅ NOUVEAUX CHAMPS POUR ENRICHIR LES DONNÉES

    @Column(length = 20)
    private String sentiment; // POSITIVE, NEGATIVE, NEUTRAL

    @Column(length = 50)
    private String creditRecommendation; // APPROVE, MONITOR, CAUTION, REJECT

    @Column(length = 30)
    private String timeHorizon; // SHORT_TERM, MEDIUM_TERM, LONG_TERM

    private Integer confidenceScore; // 0-100

    @Column(columnDefinition = "TEXT")
    private String impactAnalysis; // Analyse d'impact pour les décisions de crédit

    @Column(length = 100)
    private String relatedCountries; // Pays connexes mentionnés

    private Integer relevanceScore; // 0-100 - pertinence pour l'analyse crédit

    @Column(length = 500)
    private String keyEntities; // Entités clés: banques, entreprises, gouvernements

    private Boolean requiresAlert; // Si nécessite une alerte urgente

    private Boolean isBreakingNews; // Si c'est une info urgente
}