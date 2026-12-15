
package com.ecopulse.models;

import com.ecopulse.exceptions.CapaciteDepasseeException;
import com.ecopulse.exceptions.DonneeInvalideException;
import com.ecopulse.exceptions.EquipementIntrouvableException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Classe représentant un quartier urbain dans le système EcoPulse.
 *
 * Elle centralise la gestion des équipements urbains, des citoyens,
 * des alertes et des interventions de maintenance.
 *
 * Elle permet également de calculer les bilans énergétiques,
 * les réserves hydriques et le score écologique du quartier.
 *
 * Exemple d'utilisation : Centre Urbain Nord à Tunis.
 */
public class Quartier {

    // Identifiant unique du quartier.
    private final String idQuartier;

    // Nom du quartier.
    private final String nom;

    // Superficie du quartier exprimée en hectares.
    private final double superficieHa;

    // Indicateur représentant la performance écologique du quartier.
    private double ecoScore;

    // Liste privée contenant les équipements urbains du quartier.
    private final List<EquipementUrbain> equipements;

    // Liste des citoyens inscrits dans le quartier.
    private final List<Citoyen> citoyens;

    // Liste des alertes urbaines enregistrées.
    private final List<AlerteUrbaine> alertes;

    // Liste des interventions de maintenance effectuées ou planifiées.
    private final List<InterventionMaintenance> interventions;

    /**
     * Constructeur permettant de créer un quartier.
     *
     * @param idQuartier identifiant du quartier
     * @param nom nom du quartier
     * @param superficieHa superficie exprimée en hectares
     * @param ecoScore score écologique initial
     *
     * Les quatre listes sont initialisées vides lors de la création.
     */
    public Quartier(String idQuartier, String nom, double superficieHa, double ecoScore) {
        this.idQuartier = idQuartier;
        this.nom = nom;
        this.superficieHa = superficieHa;
        this.ecoScore = ecoScore;

        // Initialisation des listes destinées à stocker les données du quartier.
        this.equipements = new ArrayList<>();
        this.citoyens = new ArrayList<>();
        this.alertes = new ArrayList<>();
        this.interventions = new ArrayList<>();
    }

    /**
     * Ajoute un nouvel équipement urbain au quartier.
     *
     * Trois contrôles sont effectués :
     * - Vérification de la validité de l'équipement et de son identifiant.
     * - Vérification de la capacité maximale de 30 équipements.
     * - Vérification de l'unicité de l'identifiant.
     *
     * Après l'ajout, l'EcoScore du quartier est recalculé.
     *
     * @param eq équipement urbain à ajouter
     * @throws DonneeInvalideException si les données sont invalides
     * @throws CapaciteDepasseeException si la capacité maximale est atteinte
     */
    public void ajouterEquipement(EquipementUrbain eq)
            throws DonneeInvalideException, CapaciteDepasseeException {

        // Vérification de l'existence de l'équipement et de son identifiant.
        if (eq == null || eq.getId() == null || eq.getId().isBlank()) {
            throw new DonneeInvalideException(
                    "L'identifiant de l'équipement est invalide ou vide.");
        }

        // Limitation du nombre total d'équipements à 30.
        if (equipements.size() >= 30) {
            throw new CapaciteDepasseeException(
                    "Capacité maximale du parc urbain atteinte (30 infrastructures).");
        }

        // Vérification de l'unicité de l'identifiant à l'aide d'un Stream.
        // anyMatch retourne true dès qu'un équipement possède le même identifiant.
        boolean existe = equipements.stream()
                .anyMatch(e -> e.getId().equalsIgnoreCase(eq.getId()));

        if (existe) {
            throw new DonneeInvalideException(
                    "Un équipement avec l'ID '" + eq.getId()
                            + "' existe déja dans le quartier.");
        }

        // Ajout de l'équipement après validation des conditions.
        this.equipements.add(eq);

        // Mise à jour du score écologique après la modification du parc urbain.
        calculerEcoScore();
    }

    /**
     * Supprime un équipement du quartier à partir de son identifiant.
     *
     * La suppression est suivie d'un recalcul de l'EcoScore.
     *
     * @param id identifiant de l'équipement à supprimer
     * @return true si la suppression est effectuée
     * @throws EquipementIntrouvableException si l'identifiant est invalide
     * ou si aucun équipement correspondant n'existe
     */
    public boolean supprimerEquipement(String id)
            throws EquipementIntrouvableException {

        // Vérification de la validité de l'identifiant fourni.
        if (id == null || id.isBlank()) {
            throw new EquipementIntrouvableException(
                    "Identifiant d'équipement non fourni.");
        }

        // removeIf supprime tous les équipements correspondant à la condition.
        // La comparaison des identifiants ne tient pas compte des majuscules.
        boolean removed = this.equipements.removeIf(
                e -> e.getId().equalsIgnoreCase(id));

        // Une exception est déclenchée si aucun équipement n'a été supprimé.
        if (!removed) {
            throw new EquipementIntrouvableException(
                    "équipement introuvable avec l'identifiant : " + id);
        }

        // Actualisation du score écologique après la suppression.
        calculerEcoScore();

        return true;
    }

    /**
     * Inscrit un nouveau citoyen dans le quartier.
     *
     * Le nom et l'adresse email sont nettoyés puis vérifiés.
     * L'adresse email doit être unique dans le quartier.
     *
     * Un identifiant automatique est ensuite attribué au citoyen.
     *
     * @param nomComplet nom complet du citoyen
     * @param email adresse électronique du citoyen
     * @return le nouvel objet Citoyen créé
     * @throws DonneeInvalideException si les informations fournies sont invalides
     */
    public Citoyen inscrireCitoyen(String nomComplet, String email)
            throws DonneeInvalideException {

        // trim() supprime les espaces inutiles au début et à la fin.
        // L'adresse email est également convertie en minuscules.
        String nomNettoye = (nomComplet == null) ? "" : nomComplet.trim();
        String emailNettoye = (email == null) ? "" : email.trim().toLowerCase();

        // Vérification du format du nom à l'aide d'une expression régulière.
        if (nomNettoye.length() < 3
                || !nomNettoye.matches("^[\\p{L}][\\p{L} '-]{1,58}[\\p{L}]$")) {
            throw new DonneeInvalideException(
                    "Nom invalide (minimum 3 lettres, sans chiffres).");
        }

        // Vérification du format de l'adresse email.
        if (emailNettoye.isEmpty()
                || !emailNettoye.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new DonneeInvalideException(
                    "Adresse email invalide (ex: nom@domaine.tn).");
        }

        // Vérification qu'aucun autre citoyen ne possède cette adresse email.
        if (rechercherCitoyenParEmail(emailNettoye).isPresent()) {
            throw new DonneeInvalideException(
                    "Cet email est déja enregistré dans le quartier.");
        }

        // Génération d'un identifiant unique pour le nouveau citoyen.
        String idGenere = genererIdCitoyenUnique();

        // Création du citoyen avec un solde initial de zéro EcoPoint.
        Citoyen nouveau = new Citoyen(idGenere, nomNettoye, emailNettoye, 0);

        // Enregistrement du citoyen dans la liste du quartier.
        this.citoyens.add(nouveau);

        return nouveau;
    }

    /**
     * Recherche un citoyen à partir de son adresse email.
     *
     * La recherche utilise un Stream pour parcourir la liste
     * et findFirst pour récupérer le premier résultat correspondant.
     *
     * @param email adresse email recherchée
     * @return un Optional contenant le citoyen trouvé ou vide si absent
     */
    public Optional<Citoyen> rechercherCitoyenParEmail(String email) {

        // Si l'email est null, aucun résultat ne peut être retourné.
        if (email == null) return Optional.empty();

        return citoyens.stream()
                // Filtrage des citoyens possédant l'adresse email recherchée.
                .filter(c -> c.getEmail() != null
                        && c.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

    /**
     * Génère automatiquement un identifiant unique pour un citoyen.
     *
     * Les identifiants suivent le format CIT-101, CIT-102, etc.
     * La méthode recherche le plus grand numéro existant avant
     * de générer un nouvel identifiant disponible.
     *
     * @return le nouvel identifiant généré
     */
    private String genererIdCitoyenUnique() {

        // Le compteur commence à 100.
        int maxNum = 100;

        // Parcours des citoyens déjà enregistrés pour rechercher le numéro maximal.
        for (Citoyen c : citoyens) {
            String id = c.getIdCitoyen();

            // Seuls les identifiants commençant par CIT- sont pris en compte.
            if (id != null && id.startsWith("CIT-")) {
                try {
                    // Extraction et conversion de la partie numérique de l'identifiant.
                    int num = Integer.parseInt(id.substring(4));

                    if (num > maxNum) maxNum = num;

                } catch (NumberFormatException ignored) {
                    // Un identifiant dont la partie numérique est invalide est ignoré.
                }
            }
        }

        String candidat;

        // Génération d'un identifiant jusqu'à trouver un numéro disponible.
        do {
            maxNum++;
            candidat = "CIT-" + maxNum;

        } while (idCitoyenExiste(candidat));

        return candidat;
    }

    /**
     * Vérifie si un identifiant existe déjà dans la liste des citoyens.
     *
     * @param idRecherche identifiant à vérifier
     * @return true si l'identifiant existe, false sinon
     */
    private boolean idCitoyenExiste(String idRecherche) {

        // anyMatch vérifie si au moins un citoyen possède cet identifiant.
        return citoyens.stream()
                .anyMatch(c -> idRecherche.equalsIgnoreCase(c.getIdCitoyen()));
    }

    /**
     * Ajoute une intervention de maintenance à la liste du quartier.
     *
     * @param intervention intervention à enregistrer
     */
    public void ajouterIntervention(InterventionMaintenance intervention) {

        // Une intervention est ajoutée uniquement si elle n'est pas null.
        if (intervention != null) {
            this.interventions.add(intervention);
        }
    }

    /**
     * Calcule le bilan électrique global du quartier.
     *
     * La méthode parcourt les équipements et sélectionne uniquement
     * ceux qui appartiennent à la classe EquipementEnergetique.
     *
     * Les bilans énergétiques sont ensuite additionnés.
     *
     * @return bilan électrique total arrondi à une décimale, en kW
     */
    public double calculerBilanElectriqueKw() {

        double bilan = 0.0;

        for (EquipementUrbain eq : equipements) {

            // instanceof vérifie si l'équipement est énergétique.
            // energetique représente la référence typée de cet équipement.
            if (eq instanceof EquipementEnergetique energetique) {
                bilan += energetique.calculerBilanEnergetique();
            }
        }

        // Arrondi du résultat à une décimale.
        return Math.round(bilan * 10.0) / 10.0;
    }

    /**
     * Calcule la quantité totale d'eau disponible dans le quartier.
     *
     * Seuls les équipements de stockage hydrique actifs sont pris en compte.
     *
     * @return volume total d'eau disponible arrondi à une décimale, en litres
     */
    public double calculerReserveHydriqueLitres() {

        double totalLitres = 0.0;

        for (EquipementUrbain eq : equipements) {

            // Vérification du type de l'équipement et de son état actif.
            if (eq instanceof StockageHydrique stockage && stockage.isActif()) {
                totalLitres += stockage.getVolumeActuelLitres();
            }
        }

        // Arrondi du volume total à une décimale.
        return Math.round(totalLitres * 10.0) / 10.0;
    }

    /**
     * Calcule le score écologique global du quartier.
     *
     * Le calcul prend en considération :
     * - L'état de santé moyen des équipements.
     * - Le bilan énergétique.
     * - Les réserves d'eau disponibles.
     * - Le nombre d'équipements fonctionnant en mode écologique.
     *
     * Le résultat final est limité à une valeur comprise entre 0 et 100.
     *
     * @return score écologique du quartier
     */
    public double calculerEcoScore() {

        // Un quartier sans équipement possède un score écologique nul.
        if (equipements.isEmpty()) {
            this.ecoScore = 0.0;
            return 0.0;
        }

        // Calcul de la moyenne des états de santé des équipements.
        // mapToDouble transforme chaque état de santé en valeur numérique.
        // average() calcule ensuite la moyenne.
        double santeMoyenne = equipements.stream()
                .mapToDouble(EquipementUrbain::getEtatSante)
                .average()
                .orElse(70.0);

        // Récupération du bilan électrique global.
        double bilanKw = calculerBilanElectriqueKw();

        // Calcul du bonus ou du malus lié au bilan énergétique.
        // Math.min et Math.max limitent respectivement les valeurs positives et négatives.
        double bonusEnergie = bilanKw >= 0
                ? Math.min(15.0, bilanKw * 0.4)
                : Math.max(-15.0, bilanKw * 0.3);

        // Calcul du bonus lié à la quantité d'eau disponible.
        double reserveLitres = calculerReserveHydriqueLitres();
        double bonusEau = Math.min(12.0, (reserveLitres / 50000.0) * 12.0);

        // Comptage des équipements pilotables fonctionnant en mode écologique.
        long nbPilotablesEco = equipements.stream()
                .filter(e -> e instanceof Pilotable p && p.estEnModeEco())
                .count();

        // Chaque équipement pilotable en mode écologique apporte 3 points.
        double bonusEcoMode = nbPilotablesEco * 3.0;

        // Calcul du score final en combinant les différents indicateurs.
        double score = (santeMoyenne * 0.72)
                + bonusEnergie
                + bonusEau
                + bonusEcoMode;

        // Limitation du score entre 0 et 100 et arrondi à une décimale.
        this.ecoScore = Math.max(
                0.0,
                Math.min(100.0, Math.round(score * 10.0) / 10.0)
        );

        return this.ecoScore;
    }

    /**
     * Simule une alerte urbaine selon le type de crise choisi.
     *
     * Chaque type de crise possède un niveau de gravité prédéfini.
     * Une alerte est créée avec un identifiant automatique et la date actuelle,
     * puis enregistrée dans la liste des alertes du quartier.
     *
     * @param type type de crise à simuler
     * @return l'alerte urbaine créée
     */
    public AlerteUrbaine simulerAlerte(TypeCrise type) {

        // L'expression switch associe un niveau de gravité à chaque type de crise.
        int gravite = switch (type) {
            case PIC_ELECTRIQUE_ETE_19H -> 4;
            case ALERTE_SECHERESSE -> 5;
            case PLUIE_AUTOMNE -> 2;
            case JOURNEE_ENSOLEILLEE -> 1;
        };

        // Génération d'un identifiant contenant l'année et une partie d'un UUID.
        String idAlerte = "AL-" + LocalDate.now().getYear() + "-"
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        // Création de l'alerte avec son type, sa gravité et sa date.
        AlerteUrbaine alerte = new AlerteUrbaine(
                idAlerte, type, gravite, LocalDateTime.now());

        // Enregistrement de la nouvelle alerte dans le quartier.
        this.alertes.add(alerte);

        return alerte;
    }

    /**
     * Identifie les équipements nécessitant une maintenance.
     *
     * La méthode utilise un Stream pour filtrer les équipements
     * dont la méthode verifierMaintenance() retourne true.
     *
     * @return liste des équipements nécessitant une intervention
     */
    public List<EquipementUrbain> listerEquipementsDegrades() {

        return equipements.stream()
                .filter(EquipementUrbain::verifierMaintenance)
                .collect(Collectors.toList());
    }

    /**
     * Initialise un quartier de démonstration correspondant
     * au Centre Urbain Nord de Tunis.
     *
     * Cette méthode statique crée plusieurs équipements connectés,
     * une intervention de maintenance et une alerte urbaine.
     * Elle permet de disposer de données initiales pour les simulations.
     *
     * @return quartier initialisé avec des données de démonstration
     */
    public static Quartier initialiserDonneesCentreUrbainNord() {

        // Création du quartier avec ses informations générales.
        Quartier cun = new Quartier(
                "Q-CUN-01", "Centre Urbain Nord - Tunis", 45.0, 84.5);

        // Création de la première ombrière solaire du quartier.
        OmbriereSolaire omb01 = new OmbriereSolaire(
                "OMB-01", "Ombriére Parking Nord", "Centre Urbain Nord",
                true, 92.0, 60.0, 48.5, 300.0, 0.81, 650.0
        );

        // Création d'une borne permettant de recharger les véhicules électriques.
        BorneRecharge borne01 = new BorneRecharge(
                "BRN-01", "Borne Rapide Avenue", "Centre Urbain Nord",
                true, 42.0, 50.0, 18.0, 4, 2, true
        );

        // Création d'un réservoir connecté destiné au stockage de l'eau de pluie.
        MajelConnecte majel01 = new MajelConnecte(
                "MAJ-01", "Majel Central Parc", "Centre Urbain Nord",
                true, 88.0, 50000.0, 32000.0, "Arrosage_OK", 120.0
        );

        // Création d'un espace vert connecté pour gérer l'irrigation.
        EspaceVertConnecte ev01 = new EspaceVertConnecte(
                "EV-01", "Jardin Public CUN", "Centre Urbain Nord",
                true, 95.0, 2000.0, 450.0, 1200.0, 38.0, true
        );

        // Association du majel à l'espace vert comme source d'eau.
        ev01.setMajelSource(majel01);

        // Création d'une deuxième ombrière solaire.
        OmbriereSolaire omb02 = new OmbriereSolaire(
                "OMB-02", "Ombriére Technopole", "Centre Urbain Nord",
                true, 96.0, 45.0, 36.2, 220.0, 0.84, 650.0
        );

        // Création d'un deuxième réservoir connecté.
        MajelConnecte majel02 = new MajelConnecte(
                "MAJ-02", "Majel Esplanade Facultés", "Centre Urbain Nord",
                true, 79.0, 35000.0, 19500.0, "Arrosage_OK", 95.0
        );

        // Ajout des six équipements au quartier.
        // Les exceptions sont interceptées pour éviter l'interruption de l'initialisation.
        try {
            cun.ajouterEquipement(omb01);
            cun.ajouterEquipement(borne01);
            cun.ajouterEquipement(majel01);
            cun.ajouterEquipement(ev01);
            cun.ajouterEquipement(omb02);
            cun.ajouterEquipement(majel02);

        } catch (DonneeInvalideException | CapaciteDepasseeException ignored) {
            // Les erreurs éventuelles d'ajout sont ignorées dans cette initialisation.
        }

        // Création d'une intervention de maintenance pour la borne de recharge.
        InterventionMaintenance maint01 = new InterventionMaintenance(
                "INT-2026-08",
                LocalDate.of(2026, 7, 20),
                "etatSante = 42.0% (< 50%)",
                "PLANIFIEE"
        );

        // Planification de l'intervention sur la borne concernée.
        maint01.planifier(borne01);

        // Enregistrement de l'intervention dans le quartier.
        cun.ajouterIntervention(maint01);

        // Création d'une alerte concernant un pic de consommation électrique.
        AlerteUrbaine alerte19h = new AlerteUrbaine(
                "AL-2026-0719",
                TypeCrise.PIC_ELECTRIQUE_ETE_19H,
                4,
                LocalDateTime.of(2026, 7, 19, 19, 5)
        );

        // Ajout de l'alerte à la liste des alertes du quartier.
        cun.alertes.add(alerte19h);

        // Affectation du score écologique initial du quartier.
        cun.setEcoScore(84.5);

        return cun;
    }

    // ==================== GETTERS ET SETTERS ====================

    // Retourne l'identifiant du quartier.
    public String getIdQuartier() {
        return idQuartier;
    }

    // Retourne le nom du quartier.
    public String getNom() {
        return nom;
    }

    // Retourne la superficie du quartier en hectares.
    public double getSuperficieHa() {
        return superficieHa;
    }

    // Retourne le score écologique actuel.
    public double getEcoScore() {
        return ecoScore;
    }

    // Modifie le score écologique du quartier.
    public void setEcoScore(double ecoScore) {
        this.ecoScore = ecoScore;
    }

    /**
     * Retourne une vue non modifiable de la liste des équipements.
     * Cela empêche les modifications directes depuis l'extérieur de la classe.
     */
    public List<EquipementUrbain> getEquipements() {
        return Collections.unmodifiableList(equipements);
    }

    /**
     * Retourne une vue non modifiable de la liste des citoyens.
     */
    public List<Citoyen> getCitoyens() {
        return Collections.unmodifiableList(citoyens);
    }

    /**
     * Retourne une vue non modifiable de la liste des alertes urbaines.
     */
    public List<AlerteUrbaine> getAlertes() {
        return Collections.unmodifiableList(alertes);
    }

    /**
     * Retourne une vue non modifiable de la liste des interventions.
     */
    public List<InterventionMaintenance> getInterventions() {
        return Collections.unmodifiableList(interventions);
    }
}
