MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de la Tunisie - Rapport 2024',
    'La Tunisie fait face à des défis économiques majeurs en 2024. Le PIB s''élève à 46,5 milliards USD avec une croissance de 1,8%. L''inflation atteint 9,3% et le chômage 16,1%. La dette publique représente 88% du PIB. Les réserves de change sont à 8,2 milliards USD. La note de crédit Moody''s est B2 et S&P est B. La stabilité politique est faible (45/100) et l''indice de corruption est de 41/100. Population: 12,1 millions. PIB par habitant: 3843 USD.',
    'ref://tunisia-2024',
    'IMF/World Bank',
    'Tunisia',
    'ECONOMIC_STABILITY',
    'ELEVE',
    'La Tunisie présente un niveau de risque ÉLEVÉ avec une dette publique à 88% du PIB, une inflation à 9,3% et un chômage à 16,1%. Les réserves de change sont limitées.',
    'Dette publique: 88% PIB, Inflation: 9,3%, Chômage: 16,1%, Croissance: 1,8%',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- MAROC - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique du Maroc - Rapport 2024',
    'Le Maroc affiche une économie relativement stable en 2024. PIB de 142 milliards USD, croissance à 3,2%, inflation à 6,1% et chômage à 11,5%. Dette publique à 72% du PIB. Réserves de change solides à 36,5 milliards USD. Notes de crédit: Moody''s Ba1, S&P BB+. Stabilité politique correcte (58/100), indice de corruption 45/100. Population: 37,5 millions. PIB/habitant: 3787 USD.',
    'ref://morocco-2024',
    'IMF/World Bank',
    'Morocco',
    'ECONOMIC_STABILITY',
    'MOYEN',
    'Le Maroc présente un risque MOYEN avec une croissance de 3,2%, une inflation modérée à 6,1% et des réserves de change solides à 36,5 milliards USD.',
    'Croissance: 3,2%, Inflation: 6,1%, Dette: 72% PIB, Réserves: 36,5 Mds USD',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- FRANCE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de la France - Rapport 2024',
    'L''économie française est stable en 2024. PIB: 2940 milliards USD, croissance 1,2%, inflation 5,7%, chômage 7,3%. Dette publique élevée à 111% du PIB. Réserves de change à 219 milliards USD. Notes de crédit: Moody''s Aa2, S&P AA. Stabilité politique bonne (72/100), transparence élevée (72/100). Population: 67,8 millions. PIB/habitant: 43355 USD.',
    'ref://france-2024',
    'IMF/World Bank',
    'France',
    'ECONOMIC_STABILITY',
    'FAIBLE',
    'La France présente un risque FAIBLE avec une économie stable, malgré une dette publique élevée à 111% du PIB. Croissance modérée à 1,2%.',
    'PIB: 2940 Mds USD, Croissance: 1,2%, Dette: 111% PIB, Inflation: 5,7%',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- ALLEMAGNE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de l''Allemagne - Rapport 2024',
    'L''Allemagne, première économie européenne. PIB: 4310 milliards USD, croissance 0,8%, inflation 6,1%, chômage 5,7%. Dette publique saine à 66% du PIB. Réserves: 295 milliards USD. Notes excellentes: Moody''s Aaa, S&P AAA. Très stable politiquement (78/100), transparence maximale (79/100). Population: 83,2 millions. PIB/habitant: 51821 USD.',
    'ref://germany-2024',
    'IMF/World Bank',
    'Germany',
    'ECONOMIC_STABILITY',
    'TRES_FAIBLE',
    'L''Allemagne présente un risque TRÈS FAIBLE avec des fondamentaux économiques excellents, une dette publique maîtrisée à 66% du PIB et les meilleures notes de crédit.',
    'PIB: 4310 Mds USD, Dette: 66% PIB, Notes: AAA/Aaa, Chômage: 5,7%',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- ARABIE SAOUDITE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de l''Arabie Saoudite - Rapport 2024',
    'L''Arabie Saoudite affiche une économie forte en 2024. PIB: 1070 milliards USD, croissance 3,8%, inflation 2,3%, chômage 4,8%. Dette publique très faible à 28% du PIB. Réserves énormes: 445 milliards USD. Notes: Moody''s A1, S&P A. Stabilité moyenne (52/100), corruption modérée (53/100). Population: 36,4 millions. PIB/habitant: 29389 USD.',
    'ref://saudi-arabia-2024',
    'IMF/World Bank',
    'Saudi Arabia',
    'ECONOMIC_STABILITY',
    'FAIBLE',
    'L''Arabie Saoudite présente un risque FAIBLE grâce à des réserves massives de 445 milliards USD, une dette publique très faible à 28% du PIB et une croissance solide de 3,8%.',
    'Réserves: 445 Mds USD, Dette: 28% PIB, Croissance: 3,8%, Inflation: 2,3%',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- LIBYE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de la Libye - Rapport 2024',
    'La Libye reste dans une situation critique en 2024. PIB: 45 milliards USD, récession sévère -12,5%, inflation 5,6%, chômage 19,6%. Dette publique massive à 155% du PIB. Réserves à 75 milliards USD (pétrole). Pas de notation de crédit. Instabilité politique extrême (15/100), corruption élevée (18/100). Population: 6,9 millions. PIB/habitant: 6522 USD.',
    'ref://libya-2024',
    'IMF/World Bank',
    'Libya',
    'POLITICAL_STABILITY',
    'TRES_ELEVE',
    'La Libye présente un risque TRÈS ÉLEVÉ avec une récession de -12,5%, une instabilité politique majeure, une dette publique à 155% du PIB et un chômage à 19,6%.',
    'Récession: -12,5%, Dette: 155% PIB, Chômage: 19,6%, Instabilité politique',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- ÉGYPTE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de l''Égypte - Rapport 2024',
    'L''Égypte fait face à une inflation majeure en 2024. PIB: 398 milliards USD, croissance 3,5%, inflation critique à 33,5%, chômage 7,2%. Dette publique à 95% du PIB. Réserves limitées: 35 milliards USD. Notes: Moody''s B3, S&P B. Instabilité politique (38/100), corruption élevée (30/100). Population: 110 millions. PIB/habitant: 3618 USD.',
    'ref://egypt-2024',
    'IMF/World Bank',
    'Egypt',
    'INFLATION',
    'ELEVE',
    'L''Égypte présente un risque ÉLEVÉ avec une inflation critique à 33,5%, une dette publique à 95% du PIB et des réserves de change limitées à 35 milliards USD.',
    'Inflation: 33,5%, Dette: 95% PIB, Réserves: 35 Mds USD, Population: 110M',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- ÉTATS-UNIS - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique des États-Unis - Rapport 2024',
    'Les États-Unis maintiennent la première économie mondiale en 2024. PIB: 27370 milliards USD, croissance 2,5%, inflation 4,1%, chômage 3,8%. Dette publique élevée à 123% du PIB. Réserves: 244 milliards USD. Notes: Moody''s Aaa, S&P AA+. Stabilité bonne (75/100), transparence élevée (69/100). Population: 339 millions. PIB/habitant: 80730 USD.',
    'ref://usa-2024',
    'IMF/World Bank',
    'USA',
    'ECONOMIC_STABILITY',
    'TRES_FAIBLE',
    'Les États-Unis présentent un risque TRÈS FAIBLE avec la première économie mondiale (27370 Mds USD), une croissance solide de 2,5% et les meilleures notes de crédit malgré une dette publique élevée.',
    'PIB: 27370 Mds USD, Croissance: 2,5%, Chômage: 3,8%, Notes: AAA/Aaa',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- CHINE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de la Chine - Rapport 2024',
    'La Chine, deuxième économie mondiale en 2024. PIB: 17960 milliards USD, croissance 5,2%, inflation très faible 0,2%, chômage 5,2%. Dette publique à 83% du PIB. Réserves massives: 3220 milliards USD (les plus importantes au monde). Notes: Moody''s A1, S&P A+. Stabilité moyenne (55/100), corruption modérée (42/100). Population: 1,425 milliard. PIB/habitant: 12608 USD.',
    'ref://china-2024',
    'IMF/World Bank',
    'China',
    'ECONOMIC_STABILITY',
    'FAIBLE',
    'La Chine présente un risque FAIBLE avec la deuxième économie mondiale, des réserves de change record de 3220 milliards USD et une croissance de 5,2%.',
    'PIB: 17960 Mds USD, Réserves: 3220 Mds USD, Croissance: 5,2%',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- TURQUIE - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique de la Turquie - Rapport 2024',
    'La Turquie fait face à une hyperinflation en 2024. PIB: 906 milliards USD, croissance 4,5%, inflation catastrophique à 64,8%, chômage 9,4%. Dette publique relativement basse à 31% du PIB. Réserves: 128 milliards USD. Notes dégradées: Moody''s B3, S&P B+. Instabilité politique (42/100), corruption importante (41/100). Population: 85,3 millions. PIB/habitant: 10619 USD.',
    'ref://turkey-2024',
    'IMF/World Bank',
    'Turkey',
    'INFLATION',
    'ELEVE',
    'La Turquie présente un risque ÉLEVÉ avec une hyperinflation à 64,8%, une instabilité politique importante et des notes de crédit dégradées (B3/B+).',
    'Inflation: 64,8%, Croissance: 4,5%, Notes: B3/B+, Chômage: 9,4%',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- ============================================
-- BRÉSIL - État actuel (2024)
-- ============================================
MERGE INTO news_articles (title, content, source_url, source_name, country, category, risk_level, llm_summary, key_indicators, processed, indexed, scraped_at, analyzed_at)
KEY (source_url)
VALUES (
    'État économique du Brésil - Rapport 2024',
    'Le Brésil affiche une croissance modérée en 2024. PIB: 2330 milliards USD, croissance 2,9%, inflation 4,6%, chômage 8,0%. Dette publique à 88% du PIB. Réserves importantes: 355 milliards USD. Notes: Moody''s Ba2, S&P BB-. Stabilité politique fragile (48/100), corruption élevée (38/100). Population: 216 millions. PIB/habitant: 10796 USD.',
    'ref://brazil-2024',
    'IMF/World Bank',
    'Brazil',
    'ECONOMIC_STABILITY',
    'MOYEN',
    'Le Brésil présente un risque MOYEN avec une croissance de 2,9%, une dette publique à 88% du PIB et des réserves de change solides de 355 milliards USD.',
    'PIB: 2330 Mds USD, Croissance: 2,9%, Dette: 88% PIB, Réserves: 355 Mds',
    true,
    false,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Message de confirmation
SELECT 'Données initiales de référence insérées avec succès - 11 profils pays' AS STATUS;