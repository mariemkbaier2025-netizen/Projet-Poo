package com.ecopulse.models;

public class MajelConnecte extends EquipementHydrique implements Pilotable, StockageHydrique {
    private String qualiteEau;
    private double debitCollectePluie;

    public MajelConnecte(String id, String nom, String zone, boolean actif, double etatSante,
                         double capaciteLitres, double volumeActuelLitres,
                         String qualiteEau, double debitCollectePluie) {
        super(id, nom, zone, actif, etatSante, capaciteLitres, volumeActuelLitres);
        this.qualiteEau = qualiteEau;
        this.debitCollectePluie = Math.max(0.0, debitCollectePluie);
    }

    public void collecterEauPluie(double volumeLitres) {
        if (volumeLitres > 0 && isActif()) {
            setVolumeActuelLitres(this.volumeActuelLitres + volumeLitres);
            if (verifierNiveauEau() > 25.0) {
                this.qualiteEau = "Arrosage_OK";
            }
        }
    }

    public boolean preleverEau(double volumeLitres) {
        if (!isActif() || volumeLitres <= 0 || this.volumeActuelLitres < volumeLitres) {
            return false;
        }
        setVolumeActuelLitres(this.volumeActuelLitres - volumeLitres);
        if (verifierNiveauEau() < 15.0) {
            this.qualiteEau = "Reserve_Critique";
        }
        return true;
    }

    @Override
    public double calculerEconomie() {
        // Valorisation de l'eau pluviale stockée vs tarif SONEDE (en TND)
        return (volumeActuelLitres / 1000.0) * 1.85;
    }

    @Override
    public void adapterSelonAlerte(AlerteUrbaine alerte) {
        if (alerte == null) return;
        switch (alerte.getTypeCrise()) {
            case PLUIE_AUTOMNE -> {
                collecterEauPluie(debitCollectePluie * 45.0);
                this.qualiteEau = "Arrosage_OK";
            }
            case ALERTE_SECHERESSE -> {
                // Évaporation résiduelle et restriction stricte
                setVolumeActuelLitres(this.volumeActuelLitres * 0.96);
                if (verifierNiveauEau() < 30.0) {
                    this.qualiteEau = "Reserve_Critique";
                }
            }
            case JOURNEE_ENSOLEILLEE, PIC_ELECTRIQUE_ETE_19H -> {
                setVolumeActuelLitres(this.volumeActuelLitres * 0.99);
            }
        }
    }

    public String getQualiteEau() {
        return qualiteEau;
    }

    public void setQualiteEau(String qualiteEau) {
        this.qualiteEau = qualiteEau;
    }

    public double getDebitCollectePluie() {
        return debitCollectePluie;
    }

    public void setDebitCollectePluie(double debitCollectePluie) {
        this.debitCollectePluie = Math.max(0.0, debitCollectePluie);
    }

	@Override
	public void basculerModeEco(boolean actif) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public boolean estEnModeEco() {
		// TODO Auto-generated method stub
		return false;
	}
}