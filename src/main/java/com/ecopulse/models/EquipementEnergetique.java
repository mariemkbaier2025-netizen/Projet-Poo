package com.ecopulse.models;


//abstract : empêche de créer un nouvel objet directement (sert uniquement aux classes filles OmbriereSolaire et BorneRecharge)
//extends : hérite des attributs et méthodes de la classe mère EquipementUrbain

public abstract class EquipementEnergetique extends EquipementUrbain {
	// protected : utilisables directement dans OmbriereSolaire et BorneRecharge (classees filles)
    protected double capaciteKw;  // Puissance maximale de l'équipement (kW)
    protected double fluxActuelKw;  // Puissance produite ou consommée à l'instant t (kW)

 // Constructeur : reçoit tous les paramètres dont auront besoin OmbriereSolaire et BorneRecharge
    public EquipementEnergetique(String id, String nom, String zone, boolean actif, double etatSante,
                                 double capaciteKw, double fluxActuelKw) {
    	// super : envoie les 5 paramètres communs à la classe mère EquipementUrbain pour les remplir
        super(id, nom, zone, actif, etatSante);
       // (toujours >= 0)
        /*setCapaciteKw(capaciteKw);
        setFluxActuelKw(fluxActuelKw);*/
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
    	if (capaciteKw < 0) {
    	    this.capaciteKw = 0.0;
    	} else {
    	    this.capaciteKw = capaciteKw;
    	}
    }

    public double getFluxActuelKw() {
        return fluxActuelKw;
    }
 //  le flux actuel doit rester entre 0 et capaciteKw
    public void setFluxActuelKw(double fluxActuelKw) {
    	if (fluxActuelKw < 0) {
            this.fluxActuelKw = 0.0;
        } else if (fluxActuelKw > capaciteKw) {
            this.fluxActuelKw = capaciteKw;
        } else {
            this.fluxActuelKw = fluxActuelKw;
        }
    }
}