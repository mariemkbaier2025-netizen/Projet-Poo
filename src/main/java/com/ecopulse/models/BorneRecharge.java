package com.ecopulse.models;

public class BorneRecharge extends EquipementEnergetique implements Pilotable {
    private int nbPointsCharge;
    private int pointsOccupes;
    private boolean modeEcoActif;

    public BorneRecharge(String id, String nom, String zone, boolean actif, double etatSante,
                         double capaciteKw, double fluxActuelKw,
                         int nbPointsCharge, int pointsOccupes, boolean modeEcoActif) {
        super(id, nom, zone, actif, etatSante, capaciteKw, fluxActuelKw);
        this.nbPointsCharge = Math.max(1, nbPointsCharge);
        this.pointsOccupes = Math.max(0, Math.min(this.nbPointsCharge, pointsOccupes));
        this.modeEcoActif = modeEcoActif;
    }

    public boolean allouerCharge(double puissanceKw) {
        if (!isActif() || pointsOccupes >= nbPointsCharge || puissanceKw <= 0) {
            return false;
        }
        double puissanceEffective = modeEcoActif ? puissanceKw * 0.65 : puissanceKw;
        if (fluxActuelKw + puissanceEffective > capaciteKw) {
            return false;
        }
        pointsOccupes++;
        fluxActuelKw += puissanceEffective;
        return true;
    }

    @Override
    public double calculerBilanEnergetique() {
        // Une borne soutire de la puissance (bilan négatif pour le réseau)
        return isActif() ? -fluxActuelKw : 0.0;
    }

    @Override
    public boolean estEnModeEco() {
        return modeEcoActif;
    }

    @Override
    public void basculerModeEco(boolean actif) {
        if (this.modeEcoActif != actif) {
            this.modeEcoActif = actif;
            if (actif) {
                this.fluxActuelKw = Math.round(this.fluxActuelKw * 0.65 * 10.0) / 10.0;
            } else {
                this.fluxActuelKw = Math.min(capaciteKw, Math.round((this.fluxActuelKw / 0.65) * 10.0) / 10.0);
            }
        }
    }

    @Override
    public double calculerEconomie() {
        if (!modeEcoActif) {
            return 0.0;
        }
        // Économie réalisée grâce au bridage intelligent (35% de puissance effacée)
        double kwEvites = (fluxActuelKw / 0.65) - fluxActuelKw;
        return kwEvites * 4.0 * 0.32;
    }

    @Override
    public void adapterSelonAlerte(AlerteUrbaine alerte) {
        if (alerte == null) return;
        switch (alerte.getTypeCrise()) {
            case PIC_ELECTRIQUE_ETE_19H -> {
                basculerModeEco(true);
                this.fluxActuelKw = Math.min(this.fluxActuelKw, 18.0);
            }
            case ALERTE_SECHERESSE -> {
                basculerModeEco(true);
            }
            case JOURNEE_ENSOLEILLEE, PLUIE_AUTOMNE -> {
                basculerModeEco(false);
            }
        }
    }

    public int getNbPointsCharge() {
        return nbPointsCharge;
    }

    public void setNbPointsCharge(int nbPointsCharge) {
        this.nbPointsCharge = Math.max(1, nbPointsCharge);
    }

    public int getPointsOccupes() {
        return pointsOccupes;
    }

    public void setPointsOccupes(int pointsOccupes) {
        this.pointsOccupes = Math.max(0, Math.min(nbPointsCharge, pointsOccupes));
    }

    public boolean isModeEcoActif() {
        return modeEcoActif;
    }

    public void setModeEcoActif(boolean modeEcoActif) {
        this.modeEcoActif = modeEcoActif;
    }
}