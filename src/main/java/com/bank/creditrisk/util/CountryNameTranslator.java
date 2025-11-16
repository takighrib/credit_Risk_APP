package com.bank.creditrisk.util;

import java.util.Map;

public class CountryNameTranslator {

    /**
     * Traduction des noms de pays vers le français
     */
    private static final Map<String, String> COUNTRY_TRANSLATIONS = Map.ofEntries(
            // Anglais → Français
            Map.entry("Tunisia", "Tunisie"),
            Map.entry("France", "France"),
            Map.entry("Germany", "Allemagne"),
            Map.entry("Italy", "Italie"),
            Map.entry("Spain", "Espagne"),
            Map.entry("UK", "Royaume-Uni"),
            Map.entry("United Kingdom", "Royaume-Uni"),
            Map.entry("USA", "États-Unis"),
            Map.entry("United States", "États-Unis"),
            Map.entry("Libya", "Libye"),
            Map.entry("Algeria", "Algérie"),
            Map.entry("Morocco", "Maroc"),
            Map.entry("Egypt", "Égypte"),
            Map.entry("Turkey", "Turquie"),
            Map.entry("Saudi Arabia", "Arabie Saoudite"),
            Map.entry("UAE", "Émirats Arabes Unis"),
            Map.entry("Lebanon", "Liban"),
            Map.entry("Syria", "Syrie"),
            Map.entry("Iraq", "Irak"),
            Map.entry("Iran", "Iran"),
            Map.entry("Israel", "Israël"),
            Map.entry("Palestine", "Palestine"),
            Map.entry("Russia", "Russie"),
            Map.entry("Ukraine", "Ukraine"),
            Map.entry("China", "Chine"),
            Map.entry("Japan", "Japon"),
            Map.entry("India", "Inde"),
            Map.entry("Pakistan", "Pakistan"),
            Map.entry("Brazil", "Brésil"),
            Map.entry("Argentina", "Argentine"),
            Map.entry("Mexico", "Mexique"),
            Map.entry("Canada", "Canada"),
            Map.entry("Australia", "Australie"),
            Map.entry("South Africa", "Afrique du Sud"),
            Map.entry("Nigeria", "Nigeria"),
            Map.entry("Kenya", "Kenya"),
            Map.entry("Ethiopia", "Éthiopie"),

            // Déjà en français
            Map.entry("Tunisie", "Tunisie"),
            Map.entry("Allemagne", "Allemagne"),
            Map.entry("Royaume-Uni", "Royaume-Uni"),
            Map.entry("États-Unis", "États-Unis")
    );

    /**
     * Traduire un nom de pays en français
     */
    public static String toFrench(String countryName) {
        if (countryName == null) {
            return "Inconnu";
        }

        // Chercher dans le dictionnaire
        String translated = COUNTRY_TRANSLATIONS.get(countryName);
        if (translated != null) {
            return translated;
        }

        // Si pas trouvé, retourner l'original
        return countryName;
    }

    /**
     * Obtenir le nom en anglais (pour la détection)
     */
    public static String toEnglish(String frenchCountryName) {
        for (Map.Entry<String, String> entry : COUNTRY_TRANSLATIONS.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(frenchCountryName)) {
                return entry.getKey();
            }
        }
        return frenchCountryName;
    }
}