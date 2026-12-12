package com.ecopulse.view;

import com.ecopulse.models.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CitoyenView extends ScrollPane {

    private final Quartier quartier;
    private final Citoyen citoyenActif;
    private final Runnable onDataChanged;

    private Label lblSolde;
    private Label lblBadge;
    private ListView<String> listHistorique;
    private VBox podiumBox;

    public CitoyenView(Quartier quartier, Citoyen citoyenActif, Runnable onDataChanged) {
        this.quartier = quartier;
        this.citoyenActif = citoyenActif;
        this.onDataChanged = onDataChanged;
        setFitToWidth(true);
        getStyleClass().add("main-scroll");

        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("view-container");

        // Bandeau profil citoyen
        HBox profileCard = new HBox(20);
        profileCard.getStyleClass().add("card");
        profileCard.setAlignment(Pos.CENTER_LEFT);

        VBox infoUser = new VBox(4);
        Label title = new Label("Espace Participation Citoyenne — " + citoyenActif.getNomComplet());
        title.getStyleClass().add("page-title");
        Label email = new Label("Identifiant : " + citoyenActif.getIdCitoyen() + " • " + citoyenActif.getEmail());
        email.getStyleClass().add("page-subtitle");
        infoUser.getChildren().addAll(title, email);
        HBox.setHgrow(infoUser, Priority.ALWAYS);

        VBox badgeBox = new VBox(4);
        badgeBox.setAlignment(Pos.CENTER_RIGHT);
        lblSolde = new Label();
        lblSolde.getStyleClass().add("kpi-value-emerald");
        lblBadge = new Label();
        lblBadge.getStyleClass().add("badge-success");
        badgeBox.getChildren().addAll(lblSolde, lblBadge);

        profileCard.getChildren().addAll(infoUser, badgeBox);

        // Formulaire double : Éco-Geste & Signalement de fuite
        HBox formsRow = new HBox(20);

        // Carte 1 : Déclarer un Éco-Geste
        VBox cardGeste = new VBox(12);
        cardGeste.getStyleClass().add("card");
        HBox.setHgrow(cardGeste, Priority.ALWAYS);
        Label tGeste = new Label("1. Déclarer un Éco-Geste");
        tGeste.getStyleClass().add("card-title");

        ComboBox<String> cbGeste = new ComboBox<>(FXCollections.observableArrayList(
                "Clim à 26°C", "Réduction consommation eau", "Recharge véhicule hors pointe", "Extinction veille nocturne"
        ));
        cbGeste.setValue("Clim à 26°C");
        cbGeste.setMaxWidth(Double.MAX_VALUE);

        TextField tfEcoEstimee = new TextField("2.4");
        tfEcoEstimee.setPromptText("Économie estimée (kWh ou m³)");

        Button btnValiderGeste = new Button("Valider mon Éco-Geste (+EcoPoints)");
        btnValiderGeste.getStyleClass().add("btn-primary");
        btnValiderGeste.setMaxWidth(Double.MAX_VALUE);
        btnValiderGeste.setOnAction(e -> {
            double val = 2.0;
            try {
                val = Double.parseDouble(tfEcoEstimee.getText().trim());
            } catch (NumberFormatException ignored) {}
            citoyenActif.declarerEcoGeste(cbGeste.getValue(), val);
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });

        cardGeste.getChildren().addAll(tGeste, new Label("Type d'action :"), cbGeste, new Label("Économie estimée :"), tfEcoEstimee, btnValiderGeste);

        // Carte 2 : Signaler une fuite d'eau
        VBox cardFuite = new VBox(12);
        cardFuite.getStyleClass().add("card");
        HBox.setHgrow(cardFuite, Priority.ALWAYS);
        Label tFuite = new Label("2. Signaler une Fuite sur la Voie Publique");
        tFuite.getStyleClass().add("card-title");

        TextField tfRue = new TextField();
        tfRue.setPromptText("Localisation (ex: Avenue Habib Bourguiba / Rue du Lac)");

        ComboBox<String> cbGravite = new ComboBox<>(FXCollections.observableArrayList("Faible", "Moyenne", "Critique"));
        cbGravite.setValue("Moyenne");
        cbGravite.setMaxWidth(Double.MAX_VALUE);

        CheckBox chkConfirmAuto = new CheckBox("Simuler confirmation terrain capteur IoT (+points immédiats)");
        chkConfirmAuto.setSelected(true);

        Button btnSignaler = new Button("Envoyer le Signalement");
        btnSignaler.getStyleClass().add("btn-cyan");
        btnSignaler.setMaxWidth(Double.MAX_VALUE);
        btnSignaler.setOnAction(e -> {
            String rue = tfRue.getText().isBlank() ? "Avenue du Centre Urbain Nord" : tfRue.getText().trim();
            SignalementFuite sf = citoyenActif.signalerFuite(rue, cbGravite.getValue());
            if (chkConfirmAuto.isSelected()) {
                sf.confirmerFuite();
                citoyenActif.crediterPoints(sf.getPointsGagnes());
            }
            tfRue.clear();
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });

        cardFuite.getChildren().addAll(tFuite, new Label("Rue / Secteur :"), tfRue, new Label("Gravité estimée :"), cbGravite, chkConfirmAuto, btnSignaler);

        formsRow.getChildren().addAll(cardGeste, cardFuite);

        // Bas : Historique + Podium Classement
        HBox bottomRow = new HBox(20);

        VBox cardHist = new VBox(10);
        cardHist.getStyleClass().add("card");
        HBox.setHgrow(cardHist, Priority.ALWAYS);
        Label tHist = new Label("Historique de mes Actions Citoyennes");
        tHist.getStyleClass().add("card-title");
        listHistorique = new ListView<>();
        listHistorique.setPrefHeight(210);
        cardHist.getChildren().addAll(tHist, listHistorique);

        VBox cardPodium = new VBox(10);
        cardPodium.getStyleClass().add("card");
        cardPodium.setPrefWidth(420);
        Label tPodium = new Label("Classement EcoPoints — Centre Urbain Nord");
        tPodium.getStyleClass().add("card-title");
        podiumBox = new VBox(8);
        cardPodium.getChildren().addAll(tPodium, podiumBox);

        bottomRow.getChildren().addAll(cardHist, cardPodium);

        root.getChildren().addAll(profileCard, formsRow, bottomRow);
        setContent(root);
        refresh();
    }

    public void refresh() {
        lblSolde.setText(citoyenActif.getSoldeEcoPoints() + " EcoPoints");
        lblBadge.setText("Badge : " + citoyenActif.getBadgeEcologique());

        listHistorique.setItems(FXCollections.observableArrayList(
                citoyenActif.getActions().stream()
                        .map(Object::toString)
                        .collect(Collectors.toList())
        ));

        podiumBox.getChildren().clear();
        List<Citoyen> classement = quartier.getCitoyens().stream()
                .sorted(Comparator.comparingInt(Citoyen::getSoldeEcoPoints).reversed())
                .collect(Collectors.toList());

        int rang = 1;
        for (Citoyen c : classement) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add(c.getIdCitoyen().equals(citoyenActif.getIdCitoyen()) ? "alert-item-info" : "podium-row");

            Label lblRang = new Label("#" + rang);
            lblRang.getStyleClass().add("badge-success");
            Label lblNom = new Label(c.getNomComplet() + " (" + c.getBadgeEcologique() + ")");
            lblNom.getStyleClass().add("alert-text");
            HBox.setHgrow(lblNom, Priority.ALWAYS);
            Label lblPts = new Label(c.getSoldeEcoPoints() + " pts");
            lblPts.getStyleClass().add("kpi-desc");

            row.getChildren().addAll(lblRang, lblNom, lblPts);
            podiumBox.getChildren().add(row);
            rang++;
        }
    }
}