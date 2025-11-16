package com.bank.creditrisk.service;

import com.bank.creditrisk.config.ScrapingConfig;
import com.bank.creditrisk.entity.NewsArticle;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeleniumScrapingService {

    private final ScrapingConfigurationService configService;
    private final ScrapingConfig globalConfig;

    // 🌍 Détection automatique des pays
    private static final Map<String, String[]> COUNTRY_KEYWORDS = Map.ofEntries(
            Map.entry("Tunisia", new String[]{"tunisia", "tunisie", "tunis"}),
            Map.entry("France", new String[]{"france", "french", "paris", "français"}),
            Map.entry("Germany", new String[]{"germany", "german", "berlin", "allemagne"}),
            Map.entry("UK", new String[]{"britain", "united kingdom", "london", "british"}),
            Map.entry("USA", new String[]{"usa", "united states", "america", "washington"}),
            Map.entry("Russia", new String[]{"russia", "russian", "moscow", "russie"}),
            Map.entry("Ukraine", new String[]{"ukraine", "ukrainian", "kyiv"}),
            Map.entry("China", new String[]{"china", "chinese", "beijing", "chine"}),
            Map.entry("India", new String[]{"india", "indian", "delhi", "inde"}),
            Map.entry("Egypt", new String[]{"egypt", "cairo", "égypte"}),
            Map.entry("Libya", new String[]{"libya", "tripoli", "libye"}),
            Map.entry("Morocco", new String[]{"morocco", "casablanca", "maroc"}),
            Map.entry("Algeria", new String[]{"algeria", "algiers", "algérie"}),
            Map.entry("Spain", new String[]{"spain", "spanish", "madrid", "espagne"}),
            Map.entry("Italy", new String[]{"italy", "italian", "rome", "italie"}),
            Map.entry("Turkey", new String[]{"turkey", "turkish", "ankara", "turquie"}),
            Map.entry("Saudi Arabia", new String[]{"saudi", "arabia", "riyadh"}),
            Map.entry("UAE", new String[]{"uae", "emirates", "dubai"}),
            Map.entry("Lebanon", new String[]{"lebanon", "beirut", "liban"}),
            Map.entry("Syria", new String[]{"syria", "damascus", "syrie"}),
            Map.entry("Iraq", new String[]{"iraq", "baghdad", "irak"}),
            Map.entry("Iran", new String[]{"iran", "tehran"}),
            Map.entry("Israel", new String[]{"israel", "jerusalem"}),
            Map.entry("Palestine", new String[]{"palestine", "gaza"})
    );

    // 🏦 Mots-clés bancaires et économiques
    private static final String[] BANKING_KEYWORDS = {
            "bank", "central bank", "loan", "credit", "finance", "financial",
            "interest rate", "monetary", "currency", "exchange rate", "debt",
            "inflation", "economic", "investment", "stock market", "bond",
            "imf", "world bank", "lending", "fiscal", "budget", "liquidity",
            "economy", "trade", "export", "import", "gdp", "growth"
    };

    /**
     * 🚀 Scraping global de toutes les sources configurées
     */
    public List<NewsArticle> scrapeRecentBankingNews() {
        List<NewsArticle> allArticles = new ArrayList<>();
        WebDriver driver = null;

        try {
            List<ScrapingConfig.NewsSource> sources = configService.getEnabledSources();
            log.info("🌐 Démarrage du scraping - {} sources actives", sources.size());

            driver = initializeDriver();

            for (ScrapingConfig.NewsSource source : sources) {
                log.info("🏦 Scraping de {} (priorité: {}, type: {})",
                        source.getName(), source.getPriorityValue(), source.getType());

                try {
                    long startTime = System.currentTimeMillis();

                    List<NewsArticle> articles = scrapeBankingArticles(driver, source);
                    allArticles.addAll(articles);

                    long duration = System.currentTimeMillis() - startTime;
                    log.info("✅ {} : {} articles en {}ms",
                            source.getName(), articles.size(), duration);

                    Thread.sleep(globalConfig.getDelayBetweenRequests());

                } catch (Exception e) {
                    log.error("❌ Erreur scraping {} : {}", source.getName(), e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("❌ Erreur globale Selenium : {}", e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
                log.info("🔌 ChromeDriver fermé");
            }
        }

        log.info("📊 Total final : {} articles pertinents", allArticles.size());
        return allArticles;
    }

    /**
     * 🧠 Scraping ciblé d'une source spécifique
     */
    private List<NewsArticle> scrapeBankingArticles(WebDriver driver, ScrapingConfig.NewsSource source) {
        List<NewsArticle> articles = new ArrayList<>();
        Set<String> seenUrls = new HashSet<>();

        try {
            // Configurer le timeout pour cette source
            int timeout = source.getTimeoutValue(globalConfig.getTimeout());
            driver.manage().timeouts().pageLoadTimeout(
                    java.time.Duration.ofMillis(timeout)
            );

            // Charger la page principale
            try {
                driver.get(source.getUrl());
                Thread.sleep(4000);
            } catch (org.openqa.selenium.TimeoutException e) {
                log.warn("⏱️ Timeout chargement {} ({}ms), on continue...",
                        source.getName(), timeout);
            }

            Document doc = Jsoup.parse(driver.getPageSource(), source.getUrl());

            // Extraire les liens avec le sélecteur configuré
            Elements links = doc.select(source.getSelectors().getLink());
            log.info("🔗 {} liens détectés sur {}", links.size(), source.getName());

            int maxArticles = source.getMaxArticlesValue(globalConfig.getMaxArticlesPerSource());

            for (Element link : links) {
                if (articles.size() >= maxArticles) break;

                String articleUrl = link.attr("abs:href");
                if (seenUrls.contains(articleUrl) || shouldSkipUrl(articleUrl)) continue;
                seenUrls.add(articleUrl);

                String title = link.text().trim();
                if (title.length() < 20 || !isBankingRelated(title)) continue;

                // Extraire le contenu
                String content = "";
                try {
                    content = fetchArticleContent(driver, source, articleUrl);
                } catch (org.openqa.selenium.TimeoutException e) {
                    log.debug("⏱️ Timeout article : {}", title.substring(0, Math.min(50, title.length())));
                    continue;
                } catch (Exception e) {
                    log.debug("❌ Erreur article : {}", e.getMessage());
                    continue;
                }

                if (content.length() < 100 || !isBankingRelated(content)) continue;

                LocalDateTime publishedAt = extractPublicationDate(content, doc);
                if (publishedAt != null && publishedAt.isBefore(LocalDateTime.now().minusDays(7))) {
                    log.debug("⏰ Article trop ancien : {}", title);
                    continue;
                }

                NewsArticle article = NewsArticle.builder()
                        .title(title)
                        .content(content)
                        .sourceUrl(articleUrl)
                        .sourceName(source.getName())
                        .scrapedAt(LocalDateTime.now())
                        .publishedAt(publishedAt)
                        .country(detectCountry(title + " " + content))
                        .processed(false)
                        .indexed(false)
                        .build();

                articles.add(article);
                log.debug("✓ Article ajouté : {}", title.substring(0, Math.min(60, title.length())));
            }

        } catch (org.openqa.selenium.TimeoutException e) {
            log.error("❌ Timeout complet pour {}", source.getName());
        } catch (Exception e) {
            log.error("❌ Erreur scraping {} : {}", source.getName(), e.getMessage());
        }

        return articles;
    }

    /**
     * 📄 Extraction du contenu d'un article
     */
    private String fetchArticleContent(WebDriver driver, ScrapingConfig.NewsSource source, String url) {
        try {
            driver.manage().timeouts().pageLoadTimeout(java.time.Duration.ofSeconds(15));
            driver.get(url);
            Thread.sleep(2500);

            driver.manage().timeouts().pageLoadTimeout(
                    java.time.Duration.ofMillis(source.getTimeoutValue(globalConfig.getTimeout()))
            );

            Document doc = Jsoup.parse(driver.getPageSource(), url);

            // Utiliser le sélecteur configuré
            String contentSelector = source.getSelectors().getContent();
            Elements paragraphs = doc.select(contentSelector);

            StringBuilder sb = new StringBuilder();
            for (Element p : paragraphs) {
                String text = p.text().trim();
                if (text.length() > 40) {
                    sb.append(text).append(" ");
                    if (sb.length() > 3000) break;
                }
            }

            return sb.toString().trim();

        } catch (org.openqa.selenium.TimeoutException e) {
            throw e;
        } catch (Exception e) {
            log.debug("❌ Erreur contenu : {}", e.getMessage());
            return "";
        }
    }

    /**
     * 🕵️ Extraction de date
     */
    private LocalDateTime extractPublicationDate(String content, Document doc) {
        try {
            Element meta = doc.selectFirst("meta[property=article:published_time], meta[name=date], time[datetime]");
            if (meta != null) {
                String dateStr = meta.hasAttr("content") ? meta.attr("content") : meta.attr("datetime");
                try {
                    return ZonedDateTime.parse(dateStr, DateTimeFormatter.ISO_DATE_TIME).toLocalDateTime();
                } catch (Exception e) {
                    log.debug("Format date non ISO : {}", dateStr);
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * 🧩 Vérifie pertinence thématique
     */
    private boolean isBankingRelated(String text) {
        if (text == null || text.isBlank()) return false;
        String lower = text.toLowerCase();
        for (String keyword : BANKING_KEYWORDS) {
            if (lower.contains(keyword)) return true;
        }
        return false;
    }

    /**
     * 🔍 Détection du pays
     */
    private String detectCountry(String text) {
        if (text == null) return "Unknown";
        text = text.toLowerCase();
        for (Map.Entry<String, String[]> entry : COUNTRY_KEYWORDS.entrySet()) {
            for (String kw : entry.getValue()) {
                if (text.contains(kw)) return entry.getKey();
            }
        }
        return "Unknown";
    }

    /**
     * ❌ Filtrage des URL non pertinentes
     */
    private boolean shouldSkipUrl(String url) {
        if (url == null || url.isEmpty()) return true;
        String lower = url.toLowerCase();
        return lower.contains("/video/") || lower.contains("/live/")
                || lower.contains("/sport") || lower.contains("/weather")
                || lower.contains("/culture") || lower.contains("/entertainment")
                || lower.contains("/opinion") || lower.contains("/podcast");
    }

    /**
     * 🚀 Initialisation du WebDriver
     */
    private WebDriver initializeDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--headless=new",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080",
                "--disable-blink-features=AutomationControlled",
                "--user-agent=" + globalConfig.getUserAgent()
        );
        options.setExperimentalOption("prefs", Map.of(
                "profile.managed_default_content_settings.images", 2,
                "profile.default_content_setting_values.notifications", 2
        ));

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(
                java.time.Duration.ofMillis(globalConfig.getTimeout())
        );
        driver.manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(5));

        return driver;
    }
}