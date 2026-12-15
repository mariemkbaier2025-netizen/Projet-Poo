
package com.ecopulse.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Classe représentant un citoyen dans le système EcoPulse.
 *
 * Elle permet de gérer les informations personnelles du citoyen,
 * ses actions écologiques, son solde de points et son badge écologique.
 *
 * Un citoyen peut déclarer des éco-gestes et signaler des fuites d'eau.
 */
public class Citoyen {

    // Identifiant unique permettant d'identifier chaque citoyen.
    private String idCitoyen;

    // Nom et prénom du citoyen.
    private String nomComplet;

    // Adresse électronique utilisée pour identifier le citoyen.
    private String email;

    // Solde total des EcoPoints accumulés grâce aux actions écologiques.
    private int soldeEcoPoints;

    // Liste contenant l'ensemble des actions réalisées par le citoyen.
    // final empêche de remplacer la liste, mais permet d'ajouter des actions.
    private final List<ActionCitoyenne> actions;

    /**
     * Constructeur permettant de créer un nouveau citoyen.
     *
     * @param idCitoyen identifiant du citoyen
     * @param nomComplet nom complet du citoyen
     * @param email adresse électronique du citoyen
     * @param soldeEcoPoints solde initial de points écologiques
     *
     * Le solde initial ne peut pas être négatif.
     */
    public Citoyen(String idCitoyen, String nomComplet, String email, int soldeEcoPoints) {
        this.idCitoyen = idCitoyen;
        this.nomComplet = nomComplet;
        this.email = email;

        // Math.max garantit que le solde initial est au minimum égal à zéro.
        this.soldeEcoPoints = Math.max(0, soldeEcoPoints);

        // Création d'une nouvelle liste vide pour enregistrer les actions du citoyen.
        this.actions = new ArrayList<>();
    }

    /**
     * Permet au citoyen de déclarer un geste écologique.
     *
     * Un identifiant unique est généré pour l'action.
     * Le geste est ensuite validé, ajouté à la liste des actions
     * et les points obtenus sont crédités au citoyen.
     *
     * @param type type du geste écologique réalisé
     * @param val valeur associée au geste
     * @return l'objet EcoGeste créé et validé
     */
    public EcoGeste declarerEcoGeste(String type, double val) {

        // Génération automatique d'un identifiant pour le nouvel éco-geste.
        String idAct = "ACT-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        // Création de l'éco-geste avec son identifiant, sa date, son type et sa valeur.
        EcoGeste geste = new EcoGeste(idAct, LocalDateTime.now(), type, val);

        // Validation du geste afin de calculer les points correspondants.
        geste.validerAction();

        // Enregistrement du geste dans l'historique des actions du citoyen.
        this.actions.add(geste);

        // Ajout des points gagnés au solde total du citoyen.
        crediterPoints(geste.getPointsGagnes());

        return geste;
    }

    /**
     * Permet au citoyen de signaler une fuite d'eau.
     *
     * Le signalement est créé avec un identifiant unique et la date actuelle,
     * puis ajouté à l'historique des actions du citoyen.
     *
     * @param rue rue où la fuite a été constatée
     * @param gravite niveau de gravité de la fuite
     * @return l'objet SignalementFuite créé
     */
    public SignalementFuite signalerFuite(String rue, String gravite) {

        // Génération d'un identifiant unique pour le signalement.
        String idAct = "ACT-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        // Création du signalement avec sa date, sa localisation et sa gravité.
        SignalementFuite fuite = new SignalementFuite(idAct, LocalDateTime.now(), rue, gravite);

        // Ajout du signalement à l'historique des actions du citoyen.
        this.actions.add(fuite);

        return fuite;
    }

    /**
     * Ajoute des points au solde écologique du citoyen.
     *
     * Seules les valeurs strictement positives sont prises en compte.
     *
     * @param points nombre de points à créditer
     */
    public void crediterPoints(int points) {
        if (points > 0) {
            this.soldeEcoPoints += points;
        }
    }

    /**
     * Détermine le badge écologique du citoyen selon son solde de points.
     *
     * Trois niveaux de badges sont disponibles :
     * - À partir de 500 points : Gardien de Tunis.
     * - À partir de 250 points : Ambassadeur Vert.
     * - En dessous de 250 points : Éco-Débutant.
     *
     * @return le nom du badge correspondant au solde actuel
     */
    public String getBadgeEcologique() {
        if (soldeEcoPoints >= 500) {
            return "Gardien de Tunis";
        } else if (soldeEcoPoints >= 250) {
            return "Ambassadeur Vert";
        } else {
            return "Éco-Débutant";
        }
    }

    // Retourne l'identifiant du citoyen.
    public String getIdCitoyen() {
        return idCitoyen;
    }

    // Modifie l'identifiant du citoyen.
    public void setIdCitoyen(String idCitoyen) {
        this.idCitoyen = idCitoyen;
    }

    // Retourne le nom complet du citoyen.
    public String getNomComplet() {
        return nomComplet;
    }

    // Modifie le nom complet du citoyen.
    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    // Retourne l'adresse électronique du citoyen.
    public String getEmail() {
        return email;
    }

    // Modifie l'adresse électronique du citoyen.
    public void setEmail(String email) {
        this.email = email;
    }

    // Retourne le solde actuel des EcoPoints.
    public int getSoldeEcoPoints() {
        return soldeEcoPoints;
    }

    // Modifie le solde des EcoPoints en empêchant une valeur négative.
    public void setSoldeEcoPoints(int soldeEcoPoints) {
        this.soldeEcoPoints = Math.max(0, soldeEcoPoints);
    }

    /**
     * Retourne la liste des actions sous forme non modifiable.
     *
     * Collections.unmodifiableList empêche le code extérieur
     * de modifier directement la liste retournée.
     *
     * @return une vue non modifiable de la liste des actions
     */
    public List<ActionCitoyenne> getActions() {
        return Collections.unmodifiableList(actions);
    }

    /**
     * Compare deux citoyens selon leur identifiant.
     *
     * @param o objet à comparer avec le citoyen actuel
     * @return true si les deux objets représentent le même identifiant
     */
    @Override
    public boolean equals(Object o) {

        // Deux références vers le même objet sont toujours égales.
        if (this == o) return true;

        // Vérification que l'objet comparé est bien un citoyen.
        if (!(o instanceof Citoyen citoyen)) return false;

        // Deux citoyens sont considérés égaux si leurs identifiants sont égaux.
        return Objects.equals(idCitoyen, citoyen.idCitoyen);
    }

    /**
     * Génère un code de hachage basé sur l'identifiant du citoyen.
     *
     * Cette méthode est redéfinie pour rester cohérente avec equals().
     *
     * @return le code de hachage du citoyen
     */
    @Override
    public int hashCode() {
        return Objects.hash(idCitoyen);
    }
}
