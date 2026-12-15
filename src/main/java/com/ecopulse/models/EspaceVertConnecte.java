
package com.ecopulse.models;

/**
 * Classe représentant un espace vert connecté dans le quartier.
 *
 * Cette classe hérite de EquipementHydrique et implémente
 * l'interface Pilotable.
 *
 * Elle permet de gérer l'humidité du sol, de déclencher
 * automatiquement l'arrosage et d'adapter son fonctionnement
 * selon les différentes alertes urbaines.
 *
 * L'objectif est d'optimiser la consommation d'eau
 * tout en préservant les espaces verts.
 */
public class EspaceVertConnecte extends EquipementHydrique implements Pilotable {

    // Superficie totale de l'espace vert exprimée en mètres carrés.
    private double superficieM2;

    // Niveau d'humidité actuel du sol exprimé en pourcentage.
    private double humiditeSolPct;

    // Indique si le mode écologique est activé.
    private boolean modeEcoActif;

    // Majel connecté utilisé comme source d'approvisionnement en eau.
    private MajelConnecte majelSource;

    /**
     * Constructeur permettant de créer un espace vert connecté.
     *
     * @param id identifiant unique de l'équipement
     * @param nom nom de l'espace vert
     * @param zone localisation de l'espace vert
     * @param actif état de fonctionnement de l'équipement
     * @param etatSante état de santé de l'équipement
     * @param capaciteLitres capacité maximale de stockage en litres
     * @param volumeActuelLitres volume d'eau actuellement disponible
     * @param superficieM2 superficie de l'espace vert en mètres carrés
     * @param humiditeSolPct humidité actuelle du sol en pourcentage
     * @param modeEcoActif indique si le mode écologique est activé
     *
     * Les valeurs de superficie et d'humidité sont limitées
     * afin de garantir des données cohérentes.
     */
    public EspaceVertConnecte(String id, String nom, String zone,
                              boolean actif, double etatSante,
                              double capaciteLitres, double volumeActuelLitres,
                              double superficieM2, double humiditeSolPct,
                              boolean modeEcoActif) {

        // Appel du constructeur de la classe mère EquipementHydrique.
        super(id, nom, zone, actif, etatSante, capaciteLitres, volumeActuelLitres);

        // La superficie minimale autorisée est de 1 m².
        this.superficieM2 = Math.max(1.0, superficieM2);

        // L'humidité du sol est limitée entre 0 % et 100 %.
        this.humiditeSolPct = Math.max(0.0, Math.min(100.0, humiditeSolPct));

        // Initialisation de l'état du mode écologique.
        this.modeEcoActif = modeEcoActif;
    }

    /**
     * Déclenche l'arrosage de l'espace vert à partir d'un majel connecté.
     *
     * L'arrosage est effectué uniquement si :
     * - L'espace vert est actif.
     * - Une source d'eau valide est disponible.
     * - L'humidité du sol est inférieure à 65 %.
     * - Le majel dispose d'une quantité d'eau suffisante.
     *
     * La quantité d'eau nécessaire dépend de l'activation du mode écologique.
     *
     * @param majel source d'eau utilisée pour l'arrosage
     * @return true si l'arrosage a été effectué, false sinon
     */
    public boolean declencherArrosage(MajelConnecte majel) {

        // Vérification de l'état de fonctionnement et de la disponibilité du majel.
        if (!isActif() || majel == null) {
            return false;
        }

        // Si le sol est déjà suffisamment humide, aucun arrosage n'est nécessaire.
        if (humiditeSolPct >= 65.0) {
            return false;
        }

        // Calcul de la quantité d'eau nécessaire selon le mode de fonctionnement.
        // Le mode écologique consomme moins d'eau que le mode normal.
        double besoinLitres = modeEcoActif
                ? superficieM2 * 0.25
                : superficieM2 * 0.45;

        // Tentative de prélèvement de l'eau depuis le majel connecté.
        if (majel.preleverEau(besoinLitres)) {

            // Mise à jour du volume d'eau de l'équipement après l'arrosage.
            setVolumeActuelLitres(this.volumeActuelLitres + besoinLitres);

            // Augmentation de l'humidité du sol selon le mode utilisé.
            // Le niveau d'humidité ne peut pas dépasser 85 % ici.
            this.humiditeSolPct = Math.min(
                    85.0,
                    this.humiditeSolPct + (modeEcoActif ? 14.0 : 22.0)
            );

            return true;
        }

        // L'arrosage échoue si le majel ne dispose pas d'assez d'eau.
        return false;
    }

    /**
     * Indique si le mode écologique est actuellement activé.
     *
     * Méthode imposée par l'interface Pilotable.
     *
     * @return true si le mode écologique est actif
     */
    @Override
    public boolean estEnModeEco() {
        return modeEcoActif;
    }

    /**
     * Active ou désactive le mode écologique.
     *
     * Méthode définie par l'interface Pilotable.
     *
     * @param actif nouvel état du mode écologique
     */
    @Override
    public void basculerModeEco(boolean actif) {
        this.modeEcoActif = actif;
    }

    /**
     * Calcule l'économie réalisée grâce au mode écologique.
     *
     * Lorsque le mode écologique est désactivé, aucune économie
     * n'est calculée.
     *
     * Le résultat est exprimé en unités monétaires selon le tarif
     * utilisé dans le calcul.
     *
     * @return valeur estimée de l'économie réalisée
     */
    @Override
    public double calculerEconomie() {

        // Aucune économie supplémentaire lorsque le mode écologique est désactivé.
        if (!modeEcoActif) {
            return 0.0;
        }

        // Estimation du volume d'eau économisé grâce au système intelligent.
        double litresEconomises = superficieM2 * 0.20;

        // Conversion des litres en mètres cubes puis application du tarif.
        return (litresEconomises / 1000.0) * 1.85;
    }

    /**
     * Adapte automatiquement le fonctionnement de l'espace vert
     * selon le type d'alerte urbaine reçue.
     *
     * Les réactions varient selon les conditions climatiques :
     * - Sécheresse : activation du mode écologique.
     * - Pluie : augmentation de l'humidité du sol.
     * - Journée ensoleillée ou pic électrique : diminution de l'humidité
     *   et possibilité de déclencher un arrosage.
     *
     * @param alerte alerte urbaine à prendre en compte
     */
    @Override
    public void adapterSelonAlerte(AlerteUrbaine alerte) {

        // Vérification de la présence d'une alerte valide.
        if (alerte == null) return;

        // Adaptation du comportement selon le type de crise.
        switch (alerte.getTypeCrise()) {

            case ALERTE_SECHERESSE -> {

                // Activation automatique du mode écologique en période de sécheresse.
                basculerModeEco(true);

                // Diminution de l'humidité du sol avec un seuil minimal de 12 %.
                this.humiditeSolPct = Math.max(
                        12.0,
                        this.humiditeSolPct - 8.0
                );

                // Déclenchement d'un arrosage si l'humidité devient critique.
                if (this.humiditeSolPct < 25.0 && majelSource != null) {
                    declencherArrosage(majelSource);
                }
            }

            case PLUIE_AUTOMNE -> {

                // La pluie naturelle augmente l'humidité du sol.
                // L'humidité est limitée à 92 % dans ce scénario.
                this.humiditeSolPct = Math.min(
                        92.0,
                        this.humiditeSolPct + 28.0
                );
            }

            case JOURNEE_ENSOLEILLEE, PIC_ELECTRIQUE_ETE_19H -> {

                // Diminution progressive de l'humidité du sol.
                this.humiditeSolPct = Math.max(
                        15.0,
                        this.humiditeSolPct - 4.0
                );

                // Un arrosage peut être déclenché lorsque l'humidité devient faible.
                if (this.humiditeSolPct < 35.0 && majelSource != null) {
                    declencherArrosage(majelSource);
                }
            }
        }
    }

    // Retourne la superficie de l'espace vert en mètres carrés.
    public double getSuperficieM2() {
        return superficieM2;
    }

    // Modifie la superficie en garantissant une valeur minimale de 1 m².
    public void setSuperficieM2(double superficieM2) {
        this.superficieM2 = Math.max(1.0, superficieM2);
    }

    // Retourne le taux actuel d'humidité du sol.
    public double getHumiditeSolPct() {
        return humiditeSolPct;
    }

    // Modifie le taux d'humidité en le limitant entre 0 % et 100 %.
    public void setHumiditeSolPct(double humiditeSolPct) {
        this.humiditeSolPct = Math.max(
                0.0,
                Math.min(100.0, humiditeSolPct)
        );
    }

    // Indique si le mode écologique est activé.
    public boolean isModeEcoActif() {
        return modeEcoActif;
    }

    // Modifie l'état du mode écologique.
    public void setModeEcoActif(boolean modeEcoActif) {
        this.modeEcoActif = modeEcoActif;
    }

    // Retourne le majel utilisé comme source d'eau.
    public MajelConnecte getMajelSource() {
        return majelSource;
    }

    // Associe un majel connecté à l'espace vert.
    public void setMajelSource(MajelConnecte majelSource) {
        this.majelSource = majelSource;
    }
}
