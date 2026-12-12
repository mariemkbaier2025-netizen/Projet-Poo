package com.ecopulse.view;

import com.ecopulse.models.Quartier;
import com.ecopulse.models.TypeCrise;
import com.ecopulse.service.SimulationService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.*;

public class SimulationView extends ScrollPane {

    private final SimulationService simulationService;
    private final Runnable onSimulationComplete;
    private TextArea consoleJournal;
    private VBox boxAlertesCritiques;
    private Label lblResultatSynthese;

    public SimulationView(Quartier quartier, Runnable onSimulationComplete) {
        this.simulationService = new SimulationService(quartier);
        this.onSimulationComplete = onSimulationComplete;
        setFitToWidth(true);
        getStyleClass().add("main-scroll");

        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("view-container");

        Label title = new Label("Simulateur de Crises Climatiques & Maintenance Prédictive");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Exécution polymorphique du diagramme de séquence sur les infrastructures du Centre Urbain Nord");
        subtitle.getStyleClass().add("page-subtitle");

        // Grille des 4 scénarios TypeCrise
        GridPane scenariosGrid = new GridPane();
        scenariosGrid.setHgap(14);
        scenariosGrid.setVgap(14);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            scenariosGrid.getColumnConstraints().add(col);
        }

        scenariosGrid.add(createScenarioCard(
                TypeCrise.JOURNEE_ENSOLEILLEE,
                "Journée Ensoleillée",
                "Irradiance 950 W/m², pleine production photovoltaïque.",
                "btn-primary"
        ), 0, 0);

        scenariosGrid.add(createScenarioCard(
                TypeCrise.PIC_ELECTRIQUE_ETE_19H,
                "Pic Électrique Été 19h",
                "Alerte niveau 4 : bridage Pilotable & contrôle santé < 50%.",
                "btn-danger"
        ), 1, 0);

        scenariosGrid.add(createScenarioCard(
                TypeCrise.ALERTE_SECHERESSE,
                "Alerte Sécheresse",
                "Alerte niveau 5 : mode éco hydrique & rationnement Majels.",
                "btn-danger"
        ), 2, 0);

        scenariosGrid.add(createScenarioCard(
                TypeCrise.PLUIE_AUTOMNE,
                "Pluie d'Automne",
                "Remplissage des Majels et suspension de l'arrosage.",
                "btn-cyan"
        ), 3, 0);

        lblResultatSynthese = new Label("Sélectionnez un scénario climatique pour lancer la simulation.");
        lblResultatSynthese.getStyleClass().add("feedback-banner");

        HBox outputRow = new HBox(20);

        VBox logCard = new VBox(10);
        logCard.getStyleClass().add("card");
        HBox.setHgrow(logCard, Priority.ALWAYS);
        Label lblLog = new Label("Journal d'Exécution Horodaté (SimulationService)");
        lblLog.getStyleClass().add("card-title");
        consoleJournal = new TextArea();
        consoleJournal.setEditable(false);
        consoleJournal.setPrefHeight(290);
        consoleJournal.getStyleClass().add("console-area");
        logCard.getChildren().addAll(lblLog, consoleJournal);

        VBox critCard = new VBox(10);
        critCard.getStyleClass().add("card");
        critCard.setPrefWidth(400);
        Label lblCrit = new Label("Alertes Critiques & Maintenances Déclenchées");
        lblCrit.getStyleClass().add("card-title");
        boxAlertesCritiques = new VBox(8);
        critCard.getChildren().addAll(lblCrit, boxAlertesCritiques);

        outputRow.getChildren().addAll(logCard, critCard);

        root.getChildren().addAll(title, subtitle, scenariosGrid, lblResultatSynthese, outputRow);
        setContent(root);
    }

    private VBox createScenarioCard(TypeCrise type, String titre, String desc, String btnStyle) {
        VBox card = new VBox(10);
        card.getStyleClass().add("kpi-card");
        card.setAlignment(Pos.TOP_LEFT);

        Label lblT = new Label(titre);
        lblT.getStyleClass().add("card-title");
        Label lblD = new Label(desc);
        lblD.getStyleClass().add("kpi-desc");
        lblD.setWrapText(true);
        VBox.setVgrow(lblD, Priority.ALWAYS);

        Button btn = new Button("Lancer Scénario");
        btn.getStyleClass().add(btnStyle);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> executerSimulation(type));

        card.getChildren().addAll(lblT, lblD, btn);
        return card;
    }

    private void executerSimulation(TypeCrise type) {
        SimulationService.ResultatSimulation res = simulationService.simulerCrise(type);

        lblResultatSynthese.setText(String.format(
                "Simulation [%s] terminée — Nouvel EcoScore : %.1f/100 | Bilan Électrique : %+.1f kW | Réserve Eau : %,.0f L | Économies : %.2f TND",
                type.name(), res.nouveauEcoScore(), res.bilanElectriqueKw(), res.reserveHydriqueLitres(), res.economieTotaleTnd()
        ));

        consoleJournal.setText(String.join("\n", res.journalEtapes()));

        boxAlertesCritiques.getChildren().clear();
        if (res.alertesCritiques().isEmpty()) {
            Label ok = new Label("Aucune alerte critique détectée pour ce scénario.");
            ok.getStyleClass().add("badge-success");
            boxAlertesCritiques.getChildren().add(ok);
        } else {
            for (String crit : res.alertesCritiques()) {
                Label l = new Label(crit);
                l.setWrapText(true);
                l.getStyleClass().add("alert-item-critical");
                boxAlertesCritiques.getChildren().add(l);
            }
        }

        if (onSimulationComplete != null) {
            onSimulationComplete.run();
        }
    }
}