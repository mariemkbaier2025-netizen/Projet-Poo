package com.ecopulse.models;

public abstract class EquipementUrbain {
    private String id;
    private String nom;
    private String zone;
    private boolean actif;
    protected double etatSante;

    public EquipementUrbain(String id, String nom, String zone, boolean actif, double etatSante) {
        this.id = id;
        this.nom = nom;
        this.zone = zone;
        this.actif = actif;
        setEtatSante(etatSante);
    }

    public abstract double calculerEconomie();

    public abstract void adapterSelonAlerte(AlerteUrbaine alerte);

    public boolean verifierMaintenance() {
        return this.etatSante < 50.0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public double getEtatSante() {
        return etatSante;
    }

    public final void setEtatSante(double etatSante) {
        if (etatSante < 0.0) {
            this.etatSante = 0.0;
        } else if (etatSante > 100.0) {
            this.etatSante = 100.0;
        } else {
            this.etatSante = etatSante;
        }
    }

    @Override
    public String toString() {
        return id + " - " + nom + " (" + String.format("%.1f", etatSante) + "%)";
    }
}