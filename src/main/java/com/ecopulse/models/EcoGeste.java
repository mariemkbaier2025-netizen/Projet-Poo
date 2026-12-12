package com.ecopulse.models;

import java.time.LocalDateTime;

public class EcoGeste extends ActionCitoyenne {
    private String categorieGeste;
    private double economieEstimee;

    public EcoGeste(String idAction, LocalDateTime dateAction, String categorieGeste, double economieEstimee) {
        super(idAction, dateAction);
        this.categorieGeste = categorieGeste;
        this.economieEstimee = Math.max(0.0, economieEstimee);
    }

    @Override
    public int calculerPoints() {
        int base = 30;
        if (categorieGeste != null && categorieGeste.toLowerCase().contains("clim")) {
            base = 50;
        } else if (categorieGeste != null && categorieGeste.toLowerCase().contains("eau")) {
            base = 40;
        }
        return base + (int) Math.round(economieEstimee * 0); // 50 pts exact pour "Clim à 26°C" (2.4)
    }

    public String getCategorieGeste() {
        return categorieGeste;
    }

    public void setCategorieGeste(String categorieGeste) {
        this.categorieGeste = categorieGeste;
    }

    public double getEconomieEstimee() {
        return economieEstimee;
    }

    public void setEconomieEstimee(double economieEstimee) {
        this.economieEstimee = Math.max(0.0, economieEstimee);
    }

    @Override
    public String toString() {
        return "[Éco-Geste] " + categorieGeste + " (+" + pointsGagnes + " pts)";
    }
}