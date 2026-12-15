
package com.ecopulse.models;

import java.time.LocalDateTime;

/**
 * Classe abstraite qui représente une action réalisée par un citoyen
 * dans le système EcoPulse.
 *
 * Elle permet de gérer les informations communes à toutes les actions
 * citoyennes, notamment leur date, leur validation et les points gagnés.
 *
 * Les classes filles doivent définir leur propre méthode de calcul des points.
 */
public abstract class ActionCitoyenne {

    // Identifiant unique permettant de distinguer chaque action citoyenne.
    private String idAction;

    // Date et heure auxquelles l'action a été réalisée.
    private LocalDateTime dateAction;

    // Nombre de points obtenus après la validation de l'action.
    // protected permet aux classes filles d'accéder directement à cet attribut.
    protected int pointsGagnes;

    // Indique si l'action a été validée ou non.
    protected boolean validee;

    /**
     * Constructeur permettant d'initialiser une nouvelle action citoyenne.
     *
     * @param idAction identifiant de l'action
     * @param dateAction date de réalisation de l'action
     *
     * Si aucune date n'est fournie (null), la date actuelle est utilisée.
     */
    public ActionCitoyenne(String idAction, LocalDateTime dateAction) {
        this.idAction = idAction;
        this.dateAction = dateAction != null ? dateAction : LocalDateTime.now();

        // Initialisation des valeurs par défaut de l'action.
        this.pointsGagnes = 0;
        this.validee = false;
    }

    /**
     * Méthode abstraite permettant de calculer les points gagnés.
     * Chaque classe fille doit fournir sa propre implémentation.
     *
     * @return le nombre de points attribués à l'action
     */
    public abstract int calculerPoints();

    /**
     * Valide l'action citoyenne et attribue les points correspondants.
     *
     * Le calcul des points est effectué uniquement si l'action
     * n'a pas déjà été validée.
     */
    public void validerAction() {
        if (!this.validee) {
            this.validee = true;
            this.pointsGagnes = calculerPoints();
        }
    }

    // Retourne l'identifiant de l'action.
    public String getIdAction() {
        return idAction;
    }

    // Modifie l'identifiant de l'action.
    public void setIdAction(String idAction) {
        this.idAction = idAction;
    }

    // Retourne la date de réalisation de l'action.
    public LocalDateTime getDateAction() {
        return dateAction;
    }

    // Modifie la date de réalisation de l'action.
    public void setDateAction(LocalDateTime dateAction) {
        this.dateAction = dateAction;
    }

    // Retourne le nombre de points gagnés.
    public int getPointsGagnes() {
        return pointsGagnes;
    }

    // Modifie le nombre de points gagnés.
    public void setPointsGagnes(int pointsGagnes) {
        this.pointsGagnes = pointsGagnes;
    }

    // Indique si l'action a été validée.
    public boolean isValidee() {
        return validee;
    }

    // Modifie l'état de validation de l'action.
    public void setValidee(boolean validee) {
        this.validee = validee;
    }
}
}