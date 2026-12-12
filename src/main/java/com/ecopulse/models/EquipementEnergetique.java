package com.ecopulse.models;

public abstract class EquipementEnergetique extends EquipementUrbain {
    protected double capaciteKw;
    protected double fluxActuelKw;

    public EquipementEnergetique(String id, String nom, String zone, boolean actif, double etatSante,
                                 double capaciteKw, double fluxActuelKw) {
        super(id, nom, zone, actif, etatSante);
        this.capaciteKw = Math.max(0.0, capaciteKw);
        this.fluxActuelKw = Math.max(0.0, fluxActuelKw);
    }

    public double calculerBilanEnergetique() {
        if (!isActif()) {
            return 0.0;
        }
        return fluxActuelKw;
    }

    public double getCapaciteKw() {
        return capaciteKw;
    }

    public void setCapaciteKw(double capaciteKw) {
        this.capaciteKw = Math.max(0.0, capaciteKw);
    }

    public double getFluxActuelKw() {
        return fluxActuelKw;
    }

    public void setFluxActuelKw(double fluxActuelKw) {
        this.fluxActuelKw = Math.max(0.0, Math.min(capaciteKw, fluxActuelKw));
    }
}