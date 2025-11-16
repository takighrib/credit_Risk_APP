package com.bank.creditrisk.repository;

import com.bank.creditrisk.entity.NewsArticle;
import com.bank.creditrisk.entity.DataCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    // Trouver les articles non traités
    List<NewsArticle> findByProcessedFalse();

    // Trouver les articles traités mais non indexés
    List<NewsArticle> findByProcessedTrueAndIndexedFalse();

    // Trouver par pays
    List<NewsArticle> findByCountry(String country);

    // Trouver par catégorie
    List<NewsArticle> findByCategory(DataCategory category);

    // Vérifier si un article existe déjà (éviter les doublons)
    Optional<NewsArticle> findBySourceUrl(String sourceUrl);

    // Articles récents d'un pays
    @Query("SELECT n FROM NewsArticle n WHERE n.country = :country " +
            "AND n.scrapedAt >= :since ORDER BY n.scrapedAt DESC")
    List<NewsArticle> findRecentByCountry(String country, LocalDateTime since);

    // Compter par pays
    @Query("SELECT n.country, COUNT(n) FROM NewsArticle n GROUP BY n.country")
    List<Object[]> countByCountry();
}