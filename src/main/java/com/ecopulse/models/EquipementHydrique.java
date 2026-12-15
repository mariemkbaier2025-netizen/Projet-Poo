package com.ecopulse.models;

// Classe abstraite pour les équipements qui utilisent de l'eau
public abstract class EquipementHydrique extends EquipementUrbain {

    // Capacité maximale et volume actuel en litres
    protected double capaciteLitres;
    protected double volumeActuelLitres;

    public EquipementHydrique(String id, String nom, String zone,
                              boolean actif, double etatSante,
                              double capaciteLitres, double volumeActuelLitres) {

        super(id, nom, zone, actif, etatSante);

        // On garde une capacité au minimum égale à 1 litre
        this.capaciteLitres = Math.max(1.0, capaciteLitres);

        // On initialise le volume actuel
        setVolumeActuelLitres(volumeActuelLitres);
    }

    // Calcule le pourcentage de remplissage
    public double verifierNiveauEau() {
        if (capaciteLitres <= 0) {
            return 0.0;
        }

        return (volumeActuelLitres / capaciteLitres) * 100.0;
    }

    public double getCapaciteLitres() {
        return capaciteLitres;
    }

    public void setCapaciteLitres(double capaciteLitres) {

        // Modifier la capacité sans dépasser la nouvelle limite
        this.capaciteLitres = Math.max(1.0, capaciteLitres);
        setVolumeActuelLitres(this.volumeActuelLitres);
    }

    public double getVolumeActuelLitres() {
        return volumeActuelLitres;
    }

    // Vérifie que le volume reste entre 0 et la capacité maximale
    public final void setVolumeActuelLitres(double volumeActuelLitres) {

        if (!Double.isFinite(volumeActuelLitres) || volumeActuelLitres < 0.0) {
            this.volumeActuelLitres = 0.0;

        } else if (volumeActuelLitres > capaciteLitres) {
            this.volumeActuelLitres = capaciteLitres;

        } else {
            this.volumeActuelLitres = volumeActuelLitres;
        }
    }
}