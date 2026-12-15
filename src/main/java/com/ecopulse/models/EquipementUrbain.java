package com.ecopulse.models;

import java.util.Objects;


 //Classe abstraite mère de toutes les infrastructures connectées du quartier.
 
public abstract class EquipementUrbain {

    // Attributs privés (encapsulation)
    private String id;
    private String nom;
    private String zone;
    private boolean actif;
    protected double etatSante;

    public EquipementUrbain(String id, String nom, String zone, boolean actif, double etatSante) {
        setId(id);
        setNom(nom);
        setZone(zone);
        this.actif = actif;
        setEtatSante(etatSante);
    }

    // Méthodes abstraites redéfinies dans chaque classe fille (polymorphisme)
    public abstract double calculerEconomie();

    public abstract void adapterSelonAlerte(AlerteUrbaine alerte);

    // Vérifie si l'équipement est dégradé (< 50%)
    public boolean verifierMaintenance() {
        return this.etatSante < 50.0;
    }

    // Getters et Setters avec contrôle des valeurs
    public String getId() {
        return id;
    }

    public final void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant de l'équipement ne peut pas être vide.");
        }
        this.id = id.trim();
    }

    public String getNom() {
        return nom;
    }

    public final void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'équipement ne peut pas être vide.");
        }
        this.nom = nom.trim();
    }

    public String getZone() {
        return zone;
    }

    public final void setZone(String zone) {
        this.zone = (zone != null) ? zone.trim() : "Centre Urbain Nord";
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

    // Borne automatiquement la santé entre 0% et 100%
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EquipementUrbain that = (EquipementUrbain) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}