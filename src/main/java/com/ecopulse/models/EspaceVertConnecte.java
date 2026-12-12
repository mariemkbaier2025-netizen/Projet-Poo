package com.ecopulse.models;

public class EspaceVertConnecte extends EquipementHydrique implements Pilotable {
    private double superficieM2;
    private double humiditeSolPct;
    private boolean modeEcoActif;
    private MajelConnecte majelSource;

    public EspaceVertConnecte(String id, String nom, String zone, boolean actif, double etatSante,
                              double capaciteLitres, double volumeActuelLitres,
                              double superficieM2, double humiditeSolPct, boolean modeEcoActif) {
        super(id, nom, zone, actif, etatSante, capaciteLitres, volumeActuelLitres);
        this.superficieM2 = Math.max(1.0, superficieM2);
        this.humiditeSolPct = Math.max(0.0, Math.min(100.0, humiditeSolPct));
        this.modeEcoActif = modeEcoActif;
    }

    public boolean declencherArrosage(MajelConnecte majel) {
        if (!isActif() || majel == null) {
            return false;
        }
        // Si le sol est déjà suffisamment humide (> 65%), inutile d'arroser
        if (humiditeSolPct >= 65.0) {
            return false;
        }
        double besoinLitres = modeEcoActif ? superficieM2 * 0.25 : superficieM2 * 0.45;
        if (majel.preleverEau(besoinLitres)) {
            setVolumeActuelLitres(this.volumeActuelLitres + besoinLitres);
            this.humiditeSolPct = Math.min(85.0, this.humiditeSolPct + (modeEcoActif ? 14.0 : 22.0));
            return true;
        }
        return false;
    }

    @Override
    public boolean estEnModeEco() {
        return modeEcoActif;
    }

    @Override
    public void basculerModeEco(boolean actif) {
        this.modeEcoActif = actif;
    }

    @Override
    public double calculerEconomie() {
        if (!modeEcoActif) {
            return 0.0;
        }
        // Goutte-à-goutte intelligent économise 45% d'eau par cycle
        double litresEconomises = superficieM2 * 0.20;
        return (litresEconomises / 1000.0) * 1.85;
    }

    @Override
    public void adapterSelonAlerte(AlerteUrbaine alerte) {
        if (alerte == null) return;
        switch (alerte.getTypeCrise()) {
            case ALERTE_SECHERESSE -> {
                basculerModeEco(true);
                this.humiditeSolPct = Math.max(12.0, this.humiditeSolPct - 8.0);
                // Arrosage micro-goutte uniquement si seuil critique < 25%
                if (this.humiditeSolPct < 25.0 && majelSource != null) {
                    declencherArrosage(majelSource);
                }
            }
            case PLUIE_AUTOMNE -> {
                // Pluie naturelle : suspension totale de l'arrosage
                this.humiditeSolPct = Math.min(92.0, this.humiditeSolPct + 28.0);
            }
            case JOURNEE_ENSOLEILLEE, PIC_ELECTRIQUE_ETE_19H -> {
                this.humiditeSolPct = Math.max(15.0, this.humiditeSolPct - 4.0);
                if (this.humiditeSolPct < 35.0 && majelSource != null) {
                    declencherArrosage(majelSource);
                }
            }
        }
    }

    public double getSuperficieM2() {
        return superficieM2;
    }

    public void setSuperficieM2(double superficieM2) {
        this.superficieM2 = Math.max(1.0, superficieM2);
    }

    public double getHumiditeSolPct() {
        return humiditeSolPct;
    }

    public void setHumiditeSolPct(double humiditeSolPct) {
        this.humiditeSolPct = Math.max(0.0, Math.min(100.0, humiditeSolPct));
    }

    public boolean isModeEcoActif() {
        return modeEcoActif;
    }

    public void setModeEcoActif(boolean modeEcoActif) {
        this.modeEcoActif = modeEcoActif;
    }

    public MajelConnecte getMajelSource() {
        return majelSource;
    }

    public void setMajelSource(MajelConnecte majelSource) {
        this.majelSource = majelSource;
    }
}