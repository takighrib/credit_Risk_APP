package com.bank.creditrisk.entity;

public enum RiskLevel {
    TRES_FAIBLE(1, "Vert foncé", "Excellent"),
    FAIBLE(2, "Vert", "Bon"),
    MOYEN(3, "Jaune", "Modéré"),
    ELEVE(4, "Orange", "Élevé"),
    TRES_ELEVE(5, "Rouge", "Très élevé");

    private final int score;
    private final String color;
    private final String label;

    RiskLevel(int score, String color, String label) {
        this.score = score;
        this.color = color;
        this.label = label;
    }

    public int getScore() { return score; }
    public String getColor() { return color; }
    public String getLabel() { return label; }
}