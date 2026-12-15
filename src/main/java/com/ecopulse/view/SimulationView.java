
package com.ecopulse.view;

// Importation des classes nécessaires du projet
import com.ecopulse.models.Quartier;
import com.ecopulse.models.TypeCrise;
import com.ecopulse.service.SimulationService;

// Importation des classes JavaFX pour la création de l'interface graphique
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;

public class SimulationView extends ScrollPane {

    // Service responsable de l'exécution des simulations climatiques
    private final SimulationService simulationService;

    // Fonction qui sera exécutée lorsque la simulation sera terminée
    private final Runnable onSimulationComplete;

    // Zone de texte qui affiche le journal des étapes de simulation
    private TextArea consoleJournal;

    // Conteneur qui affiche les alertes critiques détectées
    private VBox boxAlertesCritiques;

    // Label qui affiche le résumé des résultats de la simulation
    private Label lblResultatSynthese;


    // Constructeur de la classe SimulationView
    // Il reçoit un quartier et une fonction à exécuter après la simulation
    public SimulationView(Quartier quartier, Runnable onSimulationComplete) {

        // Initialisation du service avec le quartier concerné
        this.simulationService = new SimulationService(quartier);

        // Initialisation du callback de fin de simulation
        this.onSimulationComplete = onSimulationComplete;

        // Permet à la page de s'adapter à la largeur disponible
        setFitToWidth(true);

        // Ajout d'une classe CSS pour personnaliser la barre de défilement
        getStyleClass().add("main-scroll");


        // Création du conteneur principal vertical
        VBox root = new VBox(20);

        // Définition des marges intérieures du conteneur
        root.setPadding(new Insets(24));

        // Application d'une classe CSS
        root.getStyleClass().add("view-container");


        // Création du titre principal de la page
        Label title = new Label(
                "Simulateur de Crises Climatiques & Maintenance Prédictive"
        );
        title.getStyleClass().add("page-title");

        // Création du sous-titre explicatif
        Label subtitle = new Label(
                "Exécution polymorphique du diagramme de séquence sur les infrastructures du Centre Urbain Nord"
        );
        subtitle.getStyleClass().add("page-subtitle");


        // Création d'une grille pour afficher les quatre scénarios climatiques
        GridPane scenariosGrid = new GridPane();

        // Espacement horizontal et vertical entre les cartes
        scenariosGrid.setHgap(14);
        scenariosGrid.setVgap(14);

        // Création de quatre colonnes de largeur égale (25 % chacune)
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            scenariosGrid.getColumnConstraints().add(col);
        }


        // Première carte : scénario de journée ensoleillée
        scenariosGrid.add(createScenarioCard(
                TypeCrise.JOURNEE_ENSOLEILLEE,
                "Journée Ensoleillée",
                "Irradiance 950 W/m², pleine production photovoltaïque.",
                "btn-primary"
        ), 0, 0);


        // Deuxième carte : scénario de pic électrique en été à 19h
        scenariosGrid.add(createScenarioCard(
                TypeCrise.PIC_ELECTRIQUE_ETE_19H,
                "Pic Électrique Été 19h",
                "Alerte niveau 4 : bridage Pilotable & contrôle santé < 50%.",
                "btn-danger"
        ), 1, 0);


        // Troisième carte : scénario d'alerte sécheresse
        scenariosGrid.add(createScenarioCard(
                TypeCrise.ALERTE_SECHERESSE,
                "Alerte Sécheresse",
                "Alerte niveau 5 : mode éco hydrique & rationnement Majels.",
                "btn-danger"
        ), 2, 0);


        // Quatrième carte : scénario de pluie d'automne
        scenariosGrid.add(createScenarioCard(
                TypeCrise.PLUIE_AUTOMNE,
                "Pluie d'Automne",
                "Remplissage des Majels et suspension de l'arrosage.",
                "btn-cyan"
        ), 3, 0);


        // Message affiché avant le lancement d'une simulation
        lblResultatSynthese = new Label(
                "Sélectionnez un scénario climatique pour lancer la simulation."
        );
        lblResultatSynthese.getStyleClass().add("feedback-banner");


        // Création d'une ligne horizontale pour organiser les résultats
        HBox outputRow = new HBox(20);


        // Création de la carte contenant le journal d'exécution
        VBox logCard = new VBox(10);
        logCard.getStyleClass().add("card");

        // Permet à cette carte de prendre l'espace horizontal disponible
        HBox.setHgrow(logCard, Priority.ALWAYS);

        // Titre de la section du journal
        Label lblLog = new Label(
                "Journal d'Exécution Horodaté (SimulationService)"
        );
        lblLog.getStyleClass().add("card-title");

        // Création de la zone de texte du journal
        consoleJournal = new TextArea();

        // Empêche l'utilisateur de modifier le journal
        consoleJournal.setEditable(false);

        // Définition de la hauteur préférée de la zone de texte
        consoleJournal.setPrefHeight(290);

        // Application du style CSS
        consoleJournal.getStyleClass().add("console-area");

        // Ajout du titre et du journal dans la carte
        logCard.getChildren().addAll(lblLog, consoleJournal);


        // Création de la carte des alertes critiques
        VBox critCard = new VBox(10);
        critCard.getStyleClass().add("card");

        // Définition de sa largeur préférée
        critCard.setPrefWidth(400);

        // Titre de la section des alertes
        Label lblCrit = new Label(
                "Alertes Critiques & Maintenances Déclenchées"
        );
        lblCrit.getStyleClass().add("card-title");

        // Conteneur destiné à recevoir les alertes
        boxAlertesCritiques = new VBox(8);

        // Ajout du titre et du conteneur dans la carte
        critCard.getChildren().addAll(lblCrit, boxAlertesCritiques);


        // Ajout des deux cartes dans la ligne horizontale
        outputRow.getChildren().addAll(logCard, critCard);


        // Ajout de tous les éléments dans le conteneur principal
        root.getChildren().addAll(
                title,
                subtitle,
                scenariosGrid,
                lblResultatSynthese,
                outputRow
        );

        // Définition du contenu principal du ScrollPane
        setContent(root);
    }


    // Méthode qui permet de créer une carte représentant un scénario climatique
    // Paramètres :
    // type : type de crise associé à la carte
    // titre : titre affiché sur la carte
    // desc : description du scénario
    // btnStyle : classe CSS appliquée au bouton
    private VBox createScenarioCard(
            TypeCrise type,
            String titre,
            String desc,
            String btnStyle
    ) {

        // Création d'une carte verticale avec un espacement de 10 pixels
        VBox card = new VBox(10);

        // Application du style CSS de la carte
        card.getStyleClass().add("kpi-card");

        // Alignement des éléments en haut à gauche
        card.setAlignment(Pos.TOP_LEFT);


        // Création du titre de la carte
        Label lblT = new Label(titre);
        lblT.getStyleClass().add("card-title");

        // Création de la description du scénario
        Label lblD = new Label(desc);
        lblD.getStyleClass().add("kpi-desc");

        // Permet au texte de passer automatiquement à la ligne
        lblD.setWrapText(true);

        // Permet à la description d'occuper l'espace vertical disponible
        VBox.setVgrow(lblD, Priority.ALWAYS);


        // Création du bouton de lancement
        Button btn = new Button("Lancer Scénario");

        // Application du style CSS reçu en paramètre
        btn.getStyleClass().add(btnStyle);

        // Le bouton occupe toute la largeur disponible
        btn.setMaxWidth(Double.MAX_VALUE);

        // Au clic, exécution de la simulation correspondant au scénario
        btn.setOnAction(e -> executerSimulation(type));


        // Ajout du titre, de la description et du bouton dans la carte
        card.getChildren().addAll(lblT, lblD, btn);

        // Retourne la carte créée
        return card;
    }


    // Méthode responsable de l'exécution d'une simulation climatique
    // Elle reçoit le type de crise choisi par l'utilisateur
    private void executerSimulation(TypeCrise type) {

        // Appel du service pour exécuter la simulation
        // Le résultat contient les indicateurs, le journal et les alertes
        SimulationService.ResultatSimulation res =
                simulationService.simulerCrise(type);


        // Mise à jour du résumé des résultats
        // String.format permet de formater les valeurs numériques
        lblResultatSynthese.setText(String.format(
                "Simulation [%s] terminée — Nouvel EcoScore : %.1f/100 | Bilan Électrique : %+.1f kW | Réserve Eau : %,.0f L | Économies : %.2f TND",

                // Nom du scénario exécuté
                type.name(),

                // Nouvel EcoScore avec une décimale
                res.nouveauEcoScore(),

                // Bilan électrique avec une décimale et signe (+ ou -)
                res.bilanElectriqueKw(),

                // Réserve hydrique sans décimale
                res.reserveHydriqueLitres(),

                // Économies réalisées avec deux décimales
                res.economieTotaleTnd()
        ));


        // Récupération des étapes du journal
        // String.join assemble les différentes lignes avec un saut de ligne
        consoleJournal.setText(
                String.join("\n", res.journalEtapes())
        );


        // Suppression des anciennes alertes affichées
        // Cela permet de ne montrer que les alertes de la nouvelle simulation
        boxAlertesCritiques.getChildren().clear();


        // Vérification de la présence d'alertes critiques
        if (res.alertesCritiques().isEmpty()) {

            // Création d'un message positif si aucune alerte n'est détectée
            Label ok = new Label(
                    "Aucune alerte critique détectée pour ce scénario."
            );

            // Application du style CSS de succès
            ok.getStyleClass().add("badge-success");

            // Ajout du message dans le conteneur des alertes
            boxAlertesCritiques.getChildren().add(ok);

        } else {

            // Parcours de toutes les alertes critiques détectées
            for (String crit : res.alertesCritiques()) {

                // Création d'un label pour chaque alerte
                Label l = new Label(crit);

                // Autorise le retour à la ligne pour les alertes longues
                l.setWrapText(true);

                // Application du style CSS des alertes critiques
                l.getStyleClass().add("alert-item-critical");

                // Ajout de l'alerte dans le conteneur
                boxAlertesCritiques.getChildren().add(l);
            }
        }


        // Vérification que le callback existe avant de l'exécuter
        if (onSimulationComplete != null) {

            // Exécution de la fonction après la fin de la simulation
            onSimulationComplete.run();
        }
    }
}
