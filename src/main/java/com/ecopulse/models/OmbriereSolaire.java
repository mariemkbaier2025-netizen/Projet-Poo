package com.ecopulse.models;

public class OmbriereSolaire extends EquipementEnergetique {
    private double surfacePanneauxM2;
    private double rendementActuel;
    private double irradianceSolaire;

    public OmbriereSolaire(String id, String nom, String zone, boolean actif, double etatSante,
                           double capaciteKw, double fluxActuelKw,
                           double surfacePanneauxM2, double rendementActuel, double irradianceSolaire) {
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
        double prodBrute = (surfacePanneauxM2 * irradianceSolaire * rendementActuel) / 1000.0;
        double facteurSante = 0.6 + 0.4 * (etatSante / 100.0);
        this.fluxActuelKw = Math.min(capaciteKw, prodBrute * facteurSante);
        return this.fluxActuelKw;
    }

    @Override
    public double calculerBilanEnergetique() {
        return isActif() ? fluxActuelKw : 0.0;
    }

    @Override
    public double calculerEconomie() {
        // Économie estimée en TND/jour (tarif STEG moyen ~0.28 TND/kWh sur 5h équivalent pic)
        return fluxActuelKw * 5.0 * 0.28;
    }

    @Override
    public void adapterSelonAlerte(AlerteUrbaine alerte) {
        if (alerte == null) return;
        switch (alerte.getTypeCrise()) {
            case JOURNEE_ENSOLEILLEE -> {
                this.irradianceSolaire = 950.0;
                calculerProductionKw();
            }
            case PIC_ELECTRIQUE_ETE_19H -> {
                this.irradianceSolaire = 650.0;
                calculerProductionKw();
            }
            case ALERTE_SECHERESSE -> {
                // Légère baisse de rendement due à la poussière et chaleur extrême
                this.irradianceSolaire = 920.0;
                this.rendementActuel = Math.max(0.65, this.rendementActuel - 0.03);
                calculerProductionKw();
            }
            case PLUIE_AUTOMNE -> {
                // Nettoyage naturel des panneaux mais baisse d'ensoleillement
                this.irradianceSolaire = 240.0;
                this.rendementActuel = Math.min(0.88, this.rendementActuel + 0.04);
                calculerProductionKw();
            }
        }
    }

    public double getSurfacePanneauxM2() {
        return surfacePanneauxM2;
    }

    public void setSurfacePanneauxM2(double surfacePanneauxM2) {
        this.surfacePanneauxM2 = Math.max(0.0, surfacePanneauxM2);
    }

    public double getRendementActuel() {
        return rendementActuel;
    }

    public void setRendementActuel(double rendementActuel) {
        this.rendementActuel = Math.max(0.0, Math.min(1.0, rendementActuel));
    }

    public double getIrradianceSolaire() {
        return irradianceSolaire;
    }

    public void setIrradianceSolaire(double irradianceSolaire) {
        this.irradianceSolaire = Math.max(0.0, irradianceSolaire);
    }
}