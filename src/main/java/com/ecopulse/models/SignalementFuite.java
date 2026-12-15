
package com.ecopulse.models;

import java.time.LocalDateTime;

/**
 * Classe représentant un signalement de fuite d'eau effectué par un citoyen.
 *
 * Cette classe hérite de ActionCitoyenne et permet d'enregistrer
 * la localisation de la fuite, sa gravité estimée et son état de confirmation.
 *
 * Les points écologiques sont attribués selon la gravité de la fuite,
 * uniquement lorsque celle-ci est confirmée.
 */
public class SignalementFuite extends ActionCitoyenne {

    // Rue ou emplacement où la fuite d'eau a été signalée.
    private String localisationRue;

    // Niveau de gravité estimé de la fuite (critique, majeure, moyenne, etc.).
    private String graviteEstimee;

    // Indique si la fuite signalée a été confirmée.
    private boolean fuiteConfirmee;

    /**
     * Constructeur permettant de créer un nouveau signalement de fuite.
     *
     * @param idAction identifiant unique du signalement
     * @param dateAction date et heure du signalement
     * @param localisationRue emplacement de la fuite
     * @param graviteEstimee niveau de gravité estimé
     *
     * La fuite est considérée comme non confirmée lors de sa création.
     */
    public SignalementFuite(String idAction, LocalDateTime dateAction,
                            String localisationRue, String graviteEstimee) {

        // Appel du constructeur de la classe mère ActionCitoyenne.
        super(idAction, dateAction);

        // Initialisation des informations spécifiques au signalement.
        this.localisationRue = localisationRue;
        this.graviteEstimee = graviteEstimee;

        // Par défaut, la fuite doit encore être vérifiée.
        this.fuiteConfirmee = false;
    }

    /**
     * Confirme l'existence de la fuite signalée.
     *
     * Après confirmation, l'action citoyenne est validée
     * et les points correspondants sont calculés.
     */
    public void confirmerFuite() {

        // Modification de l'état du signalement.
        this.fuiteConfirmee = true;

        // Validation de l'action héritée et calcul des points gagnés.
        validerAction();
    }

    /**
     * Calcule le nombre de points attribués au signalement.
     *
     * Le nombre de points dépend de la gravité estimée :
     * - Critique ou majeure : 150 points.
     * - Moyenne : 100 points.
     * - Autre gravité : 60 points.
     * - Gravité non renseignée : 80 points.
     *
     * Aucune récompense n'est accordée si la fuite n'est pas confirmée.
     *
     * @return nombre de points correspondant au signalement
     */
    @Override
    public int calculerPoints() {

        // Une fuite non confirmée ne donne aucun point.
        if (!fuiteConfirmee) {
            return 0;
        }

        // Si la gravité n'est pas renseignée, 80 points sont attribués.
        if (graviteEstimee == null) return 80;

        // Sélection du nombre de points selon le niveau de gravité.
        // toLowerCase() permet de comparer les valeurs sans tenir compte
        // des majuscules et des minuscules.
        return switch (graviteEstimee.toLowerCase()) {
            case "critique", "majeure" -> 150;
            case "moyenne" -> 100;
            default -> 60;
        };
    }

    // Retourne la localisation de la fuite signalée.
    public String getLocalisationRue() {
        return localisationRue;
    }

    // Modifie la localisation de la fuite.
    public void setLocalisationRue(String localisationRue) {
        this.localisationRue = localisationRue;
    }

    // Retourne le niveau de gravité estimé de la fuite.
    public String getGraviteEstimee() {
        return graviteEstimee;
    }

    // Modifie le niveau de gravité estimé.
    public void setGraviteEstimee(String graviteEstimee) {
        this.graviteEstimee = graviteEstimee;
    }

    // Indique si la fuite a été confirmée.
    public boolean isFuiteConfirmee() {
        return fuiteConfirmee;
    }

    // Modifie l'état de confirmation de la fuite.
    public void setFuiteConfirmee(boolean fuiteConfirmee) {
        this.fuiteConfirmee = fuiteConfirmee;
    }

    /**
     * Retourne une représentation textuelle du signalement.
     *
     * Le résultat contient la localisation, la gravité estimée
     * et l'état actuel de confirmation de la fuite.
     *
     * @return description textuelle du signalement
     */
    @Override
    public String toString() {

        // Construction du texte selon l'état de confirmation de la fuite.
        String etat = fuiteConfirmee
                ? "Confirmée (+" + pointsGagnes + " pts)"
                : "En attente vérification";

        // Retourne les informations principales du signalement.
        return "[Fuite] " + localisationRue + " [" + graviteEstimee + "] - " + etat;
    }
}
