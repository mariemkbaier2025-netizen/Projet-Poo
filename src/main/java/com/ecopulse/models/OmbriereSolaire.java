package com.ecopulse.models;

public class OmbriereSolaire extends EquipementEnergetique {
    private double surfacePanneauxM2;  // Surface totale des panneaux en m²
    private double rendementActuel;  // Efficacité des panneaux entre 0.0 (0%) et 1.0 (100%)
    private double irradianceSolaire;   // Puissance du soleil reçue en W/m²

    public OmbriereSolaire(String id, String nom, String zone, boolean actif, double etatSante,
                           double capaciteKw, double fluxActuelKw,
                           double surfacePanneauxM2, double rendementActuel, double irradianceSolaire) {
    	//les 7 paramètres communs à la classe mère EquipementEnergetique
        super(id, nom, zone, actif, etatSante, capaciteKw, fluxActuelKw);
        this.surfacePanneauxM2 = Math.max(0.0, surfacePanneauxM2);
        this.rendementActuel = Math.max(0.0, Math.min(1.0, rendementActuel));
        this.irradianceSolaire = Math.max(0.0, irradianceSolaire);
    }

    public double calculerProductionKw() {
        if (!isActif()) {
            this.fluxActuelKw = 0.0;
            return 0.0;
        }
     //  division par 1000 pour convertir les Watts en kilowatts (kW)
        double prodBrute = (surfacePanneauxM2 * irradianceSolaire * rendementActuel) / 1000.0;
        // Plus l'état de santé est bas, plus le rendement diminue (entre 0.6 et 1.0)
        double facteurSante = 0.6 + 0.4 * (etatSante / 100.0);
        double prodReelle = prodBrute * facteurSante;

        // La production ne peut pas dépasser la capacité maximale de l'ombrière (capaciteKw)
        if (prodReelle > capaciteKw) {
            this.fluxActuelKw = capaciteKw;
        } else {
            this.fluxActuelKw = prodReelle;
        }

        return this.fluxActuelKw;
    }

    @Override  // redéfinit la méthode de la classe mère pour retourner l'énergie produite
    public double calculerBilanEnergetique() {
    	if (!isActif()) {
            return 0.0;
        }
        return fluxActuelKw;
    }

    @Override
 // Calcule l'économie financière réalisée en TND/jour (tarif STEG ~0.28 TND/kWh sur 5h de soleil)
    public double calculerEconomie() {
        return fluxActuelKw * 5.0 * 0.28;
    }

    @Override
    //selon le scénario climatique
    public void adapterSelonAlerte(AlerteUrbaine alerte) {
        if (alerte == null) {
        	return;
        }
        switch (alerte.getTypeCrise()) {
            case JOURNEE_ENSOLEILLEE -> {
            	// Fort ensoleillement : production maximale
                this.irradianceSolaire = 950.0;
                calculerProductionKw();
            }
            case PIC_ELECTRIQUE_ETE_19H -> {
            	// Fin de journée en été : soleil plus bas mais toujours actif
                this.irradianceSolaire = 650.0;
                calculerProductionKw();
            }
            case ALERTE_SECHERESSE -> {
                // Chaleur forte mais la poussière fait baisser le rendement (minimum 0.65)
                this.irradianceSolaire = 920.0;
                if (this.rendementActuel - 0.03 < 0.65) {
                    this.rendementActuel = 0.65;
                } else {
                    this.rendementActuel = this.rendementActuel - 0.03;
                }
                calculerProductionKw();
            }
            case PLUIE_AUTOMNE -> {
                // Moins de soleil mais la pluie nettoie les panneaux (+0.04 de rendement, max 0.88)
                this.irradianceSolaire = 240.0;
                if (this.rendementActuel + 0.04 > 0.88) {
                    this.rendementActuel = 0.88;
                } else {
                    this.rendementActuel = this.rendementActuel + 0.04;
                }
                calculerProductionKw();
            }
        }
    }

    public double getSurfacePanneauxM2() {
        return surfacePanneauxM2;
    }

    public void setSurfacePanneauxM2(double surfacePanneauxM2) {
    	if (surfacePanneauxM2 < 0) {
            this.surfacePanneauxM2 = 0.0;
        } else {
            this.surfacePanneauxM2 = surfacePanneauxM2;
        }
    }

    public double getRendementActuel() {
        return rendementActuel;
    }

    public void setRendementActuel(double rendementActuel) {
    	if (rendementActuel < 0) {
            this.rendementActuel = 0.0;
        } else if (rendementActuel > 1.0) {
            this.rendementActuel = 1.0;
        } else {
            this.rendementActuel = rendementActuel;
        }
    }

    public double getIrradianceSolaire() {
        return irradianceSolaire;
    }

    public void setIrradianceSolaire(double irradianceSolaire) {
    	if (irradianceSolaire < 0) {
            this.irradianceSolaire = 0.0;
        } else {
            this.irradianceSolaire = irradianceSolaire;
        }
        
    }
}