package com.ecopulse.models;


//implémente l'interface Pilotable
public class BorneRecharge extends EquipementEnergetique implements Pilotable {
    private int nbPointsCharge;  // Nombre total de places ou prises de recharge
    private int pointsOccupes;  // Nombre de voitures actuellement en charge
    private boolean modeEcoActif;   // true si la borne réduit sa puissance à 65% pour économiser l'énergie

    public BorneRecharge(String id, String nom, String zone, boolean actif, double etatSante,
                         double capaciteKw, double fluxActuelKw,
                         int nbPointsCharge, int pointsOccupes, boolean modeEcoActif) {
        super(id, nom, zone, actif, etatSante, capaciteKw, fluxActuelKw);
        this.nbPointsCharge = Math.max(1, nbPointsCharge);
        this.pointsOccupes = Math.max(0, Math.min(this.nbPointsCharge, pointsOccupes));
        this.modeEcoActif = modeEcoActif;
    }
      
 // brancher un nouveau véhicule avec une puissance demandée (en kW)
    public boolean allouerCharge(double puissanceKw) {
    	// Refus si la borne est en panne,éteinte, pleine, ou si la puissance est invalide
        if (!isActif() || pointsOccupes >= nbPointsCharge || puissanceKw <= 0) {
            return false;
        }
        
        
     // En mode éco, on réduit la puissance allouée de 35% (on garde 65%)
        double puissanceEffective;
        if (modeEcoActif) {
            puissanceEffective = puissanceKw * 0.65;
        } else {
            puissanceEffective = puissanceKw;
        }
        
     // Vérifie que l'ajout de cette voiture ne dépasse pas la capacité maximale (capaciteKw)
        if (fluxActuelKw + puissanceEffective > capaciteKw) {
            return false;
        }
        
        pointsOccupes++;
        fluxActuelKw += puissanceEffective;
        return true;
    }

    @Override
    //une borne consomme de l'énergie, donc le bilan est négatif (-)
    public double calculerBilanEnergetique() {
    	if (!isActif()) {
            return 0.0;
        }
        return -fluxActuelKw;
    }

    @Override   
 // Méthode qui indique si le mode éco est activé
    public boolean estEnModeEco() {
        return modeEcoActif;
    }

    @Override
 //active ou désactive le bridage à 65%
    public void basculerModeEco(boolean actif) {
        if (this.modeEcoActif != actif) {
            this.modeEcoActif = actif;
            if (actif) {
                // Réduction à 65% avec arrondi à 1 chiffre après la virgule
                double fluxReduit = this.fluxActuelKw * 0.65;
                this.fluxActuelKw = (int) (fluxReduit * 10.0 + 0.5) / 10.0;
            } else {
                // Retour à la puissance normale sans dépasser la capacité maximale
                double fluxNormal = this.fluxActuelKw / 0.65;
                fluxNormal = (int) (fluxNormal * 10.0 + 0.5) / 10.0;
                if (fluxNormal > capaciteKw) {
                    this.fluxActuelKw = capaciteKw;
                } else {
                    this.fluxActuelKw = fluxNormal;
                }
            }
        }
    }
          
 // Calcule l'économie financière en TND grâce aux 35% de puissance évitée (sur 4h à 0.32 TND/kWh)
    @Override
    public double calculerEconomie() {
        if (!modeEcoActif) {
            return 0.0;
        }
        double kwEvites = (fluxActuelKw / 0.65) - fluxActuelKw;
        return kwEvites * 4.0 * 0.32;
    }

    @Override
 // Adapte le fonctionnement de la borne selon l'alerte climatique en cours
    public void adapterSelonAlerte(AlerteUrbaine alerte) {
        if (alerte == null) {
        	return;
        	}
        
        switch (alerte.getTypeCrise()) {
            case PIC_ELECTRIQUE_ETE_19H -> {
            	// Pic électrique : on active le mode éco et on limite le flux à 18.0 kW max
                basculerModeEco(true);
                if (this.fluxActuelKw > 18.0) {
                    this.fluxActuelKw = 18.0;
                }
            }
            case ALERTE_SECHERESSE -> {
            	// Sécheresse : on réduit la charge du réseau en activant le mode éco
                basculerModeEco(true);
            }
            case JOURNEE_ENSOLEILLEE, PLUIE_AUTOMNE -> {
            	// Conditions normales : on désactive le mode éco pour recharger à pleine puissance
                basculerModeEco(false);
            }
        }
    }

    public int getNbPointsCharge() {
        return nbPointsCharge;
    }

    public void setNbPointsCharge(int nbPointsCharge) {
    	if (nbPointsCharge < 1) {
            this.nbPointsCharge = 1;
        } else {
            this.nbPointsCharge = nbPointsCharge;
        }
    }

    public int getPointsOccupes() {
        return pointsOccupes;
    }

    public void setPointsOccupes(int pointsOccupes) {
    	if (pointsOccupes < 0) {
            this.pointsOccupes = 0;
        } else if (pointsOccupes > nbPointsCharge) {
            this.pointsOccupes = nbPointsCharge;
        } else {
            this.pointsOccupes = pointsOccupes;
        }
    }

    public boolean isModeEcoActif() {
        return modeEcoActif;
    }

    public void setModeEcoActif(boolean modeEcoActif) {
        this.modeEcoActif = modeEcoActif;
    }
}