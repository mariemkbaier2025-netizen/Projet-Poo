package com.ecopulse.models;

public abstract class EquipementHydrique extends EquipementUrbain {
    protected double capaciteLitres;
    protected double volumeActuelLitres;

    public EquipementHydrique(String id, String nom, String zone, boolean actif, double etatSante,
                              double capaciteLitres, double volumeActuelLitres) {
        super(id, nom, zone, actif, etatSante);
        this.capaciteLitres = Math.max(1.0, capaciteLitres);
        setVolumeActuelLitres(volumeActuelLitres);
    }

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
        this.capaciteLitres = Math.max(1.0, capaciteLitres);
    }

    public double getVolumeActuelLitres() {
        return volumeActuelLitres;
    }

    public final void setVolumeActuelLitres(double volumeActuelLitres) {
        if (volumeActuelLitres < 0.0) {
            this.volumeActuelLitres = 0.0;
        } else if (volumeActuelLitres > capaciteLitres) {
            this.volumeActuelLitres = capaciteLitres;
        } else {
            this.volumeActuelLitres = volumeActuelLitres;
        }
    }
}