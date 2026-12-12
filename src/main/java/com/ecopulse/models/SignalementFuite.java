package com.ecopulse.models;

import java.time.LocalDateTime;

public class SignalementFuite extends ActionCitoyenne {
    private String localisationRue;
    private String graviteEstimee;
    private boolean fuiteConfirmee;

    public SignalementFuite(String idAction, LocalDateTime dateAction, String localisationRue, String graviteEstimee) {
        super(idAction, dateAction);
        this.localisationRue = localisationRue;
        this.graviteEstimee = graviteEstimee;
        this.fuiteConfirmee = false;
    }

    public void confirmerFuite() {
        this.fuiteConfirmee = true;
        validerAction();
    }

    @Override
    public int calculerPoints() {
        if (!fuiteConfirmee) {
            return 0;
        }
        if (graviteEstimee == null) return 80;
        return switch (graviteEstimee.toLowerCase()) {
            case "critique", "majeure" -> 150;
            case "moyenne" -> 100;
            default -> 60;
        };
    }

    public String getLocalisationRue() {
        return localisationRue;
    }

    public void setLocalisationRue(String localisationRue) {
        this.localisationRue = localisationRue;
    }

    public String getGraviteEstimee() {
        return graviteEstimee;
    }

    public void setGraviteEstimee(String graviteEstimee) {
        this.graviteEstimee = graviteEstimee;
    }

    public boolean isFuiteConfirmee() {
        return fuiteConfirmee;
    }

    public void setFuiteConfirmee(boolean fuiteConfirmee) {
        this.fuiteConfirmee = fuiteConfirmee;
    }

    @Override
    public String toString() {
        String etat = fuiteConfirmee ? "Confirmée (+" + pointsGagnes + " pts)" : "En attente vérification";
        return "[Fuite] " + localisationRue + " [" + graviteEstimee + "] - " + etat;
    }
}