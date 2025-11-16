package com.bank.creditrisk.entity;

public enum DataCategory {
    ECONOMIC_STABILITY("Stabilité économique"),
    INFLATION("Inflation"),
    UNEMPLOYMENT("Chômage"),
    POLITICAL_STABILITY("Stabilité politique"),
    SECURITY("Sécurité et criminalité"),
    CURRENCY_STABILITY("Stabilité monétaire"),
    DEBT_LEVEL("Endettement public"),
    BANKING_SECTOR("Secteur bancaire"),
    CORRUPTION("Corruption"),
    NATURAL_DISASTERS("Catastrophes naturelles"),
    SOCIAL_UNREST("Troubles sociaux"),
    INTERNATIONAL_RELATIONS("Relations internationales"),
    UNKNOWN("Non classifié");

    private final String description;

    DataCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
