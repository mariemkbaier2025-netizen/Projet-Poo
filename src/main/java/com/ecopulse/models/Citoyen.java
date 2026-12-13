package com.ecopulse.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Citoyen {
    private String idCitoyen;
    private String nomComplet;
    private String email;
    private int soldeEcoPoints;
    private final List<ActionCitoyenne> actions;

    public Citoyen(String idCitoyen, String nomComplet, String email, int soldeEcoPoints) {
        this.idCitoyen = idCitoyen;
        this.nomComplet = nomComplet;
        this.email = email;
        this.soldeEcoPoints = Math.max(0, soldeEcoPoints);
        this.actions = new ArrayList<>();
    }

    public EcoGeste declarerEcoGeste(String type, double val) {
        String idAct = "ACT-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        EcoGeste geste = new EcoGeste(idAct, LocalDateTime.now(), type, val);
        geste.validerAction();
        this.actions.add(geste);
        crediterPoints(geste.getPointsGagnes());
        return geste;
    }

    public SignalementFuite signalerFuite(String rue, String gravite) {
        String idAct = "ACT-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        SignalementFuite fuite = new SignalementFuite(idAct, LocalDateTime.now(), rue, gravite);
        this.actions.add(fuite);
        return fuite;
    }

    public void crediterPoints(int points) {
        if (points > 0) {
            this.soldeEcoPoints += points;
        }
    }

    public String getBadgeEcologique() {
        if (soldeEcoPoints >= 500) {
            return "Gardien de Tunis";
        } else if (soldeEcoPoints >= 250) {
            return "Ambassadeur Vert";
        } else {
            return "Éco-Débutant";
        }
    }

    public String getIdCitoyen() {
        return idCitoyen;
    }

    public void setIdCitoyen(String idCitoyen) {
        this.idCitoyen = idCitoyen;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getSoldeEcoPoints() {
        return soldeEcoPoints;
    }

    public void setSoldeEcoPoints(int soldeEcoPoints) {
        this.soldeEcoPoints = Math.max(0, soldeEcoPoints);
    }

    public List<ActionCitoyenne> getActions() {
        return Collections.unmodifiableList(actions);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Citoyen citoyen)) return false;
        return Objects.equals(idCitoyen, citoyen.idCitoyen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCitoyen);
    }
}