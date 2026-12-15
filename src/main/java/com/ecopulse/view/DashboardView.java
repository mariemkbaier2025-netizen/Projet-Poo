package com.ecopulse.view;

import com.ecopulse.models.AlerteUrbaine;
<<<<<<< HEAD
import com.ecopulse.models.EquipementEnergetique;
import com.ecopulse.models.EquipementUrbain;
import com.ecopulse.models.Quartier;
import javafx.animation.FadeTransition;
=======
import com.ecopulse.models.BorneRecharge;
import com.ecopulse.models.EquipementUrbain;
import com.ecopulse.models.OmbriereSolaire;
import com.ecopulse.models.Quartier;
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
<<<<<<< HEAD
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
=======
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;


 // Vue du tableau de bord principal (KPI, graphique énergétique et alertes).
 
public class DashboardView extends ScrollPane {

    private final Quartier quartier;

    private Label lblEcoScore;
    private ProgressBar barEcoScore;
    private Label lblBilanKw;
    private Label lblReserveEau;
    private Label lblEquipements;
    private Label lblAlertesCount;
    private PieChart pieEnergie;
    private VBox boxAlertesList;

    public DashboardView(Quartier quartier) {
        this.quartier = quartier;

        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        getStyleClass().add("dashboard-scroll");

        VBox root = new VBox(22);
        root.setPadding(new Insets(28, 30, 30, 30));
        root.getStyleClass().add("dashboard-root");

        // En-tête de la page
<<<<<<< HEAD
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label("Tableau de Bord Stratégique — " + quartier.getNom());
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Supervision temps réel • Superficie : " + quartier.getSuperficieHa()
                + " ha • ID : " + quartier.getIdQuartier());
        subtitle.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, subtitle);
        header.getChildren().add(titleBox);

        // Grille des 4 cartes KPI
        GridPane kpiGrid = new GridPane();
        kpiGrid.setHgap(16);
        kpiGrid.setVgap(16);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            kpiGrid.getColumnConstraints().add(col);
        }
=======
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox heading = new VBox(5);
        Label eyebrow = new Label("CENTRE DE PILOTAGE / VUE D'ENSEMBLE");
        eyebrow.getStyleClass().add("dashboard-eyebrow");

        Label title = new Label("Tableau de bord");
        title.getStyleClass().add("dashboard-title");

        Label subtitle = new Label(quartier.getNom()
                + "  •  " + quartier.getSuperficieHa() + " ha  •  " + quartier.getIdQuartier());
        subtitle.getStyleClass().add("dashboard-subtitle");
        heading.getChildren().addAll(eyebrow, title, subtitle);

        HBox.setHgrow(heading, Priority.ALWAYS);
        Label liveStatus = new Label("●  SUPERVISION ACTIVE");
        liveStatus.getStyleClass().add("dashboard-live-status");
        header.getChildren().addAll(heading, liveStatus);

        // Grande carte EcoScore + trois indicateurs secondaires
        HBox overview = new HBox(16);
        overview.setAlignment(Pos.CENTER_LEFT);

        VBox scoreCard = new VBox(13);
        scoreCard.getStyleClass().add("dashboard-score-card");
        HBox.setHgrow(scoreCard, Priority.ALWAYS);

        Label scoreEyebrow = new Label("PERFORMANCE ENVIRONNEMENTALE");
        scoreEyebrow.getStyleClass().add("dashboard-card-eyebrow");

        Label scoreTitle = new Label("Indice EcoScore global");
        scoreTitle.getStyleClass().add("dashboard-score-title");

        lblEcoScore = new Label("—");
        lblEcoScore.getStyleClass().add("dashboard-score-value");

        Label scoreDescription = new Label("Niveau de durabilité du quartier, calculé à partir des équipements.");
        scoreDescription.getStyleClass().add("dashboard-card-description");
        scoreDescription.setWrapText(true);
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d

        barEcoScore = new ProgressBar(0);
        barEcoScore.setMaxWidth(Double.MAX_VALUE);
        barEcoScore.getStyleClass().add("dashboard-score-progress");

        Label scoreFooter = new Label("OBJECTIF : 100 / 100");
        scoreFooter.getStyleClass().add("dashboard-score-footer");
        scoreCard.getChildren().addAll(scoreEyebrow, scoreTitle, lblEcoScore,
                scoreDescription, barEcoScore, scoreFooter);

        VBox indicators = new VBox(12);
        indicators.setPrefWidth(310);
        indicators.setMinWidth(265);

        lblBilanKw = new Label("—");
        VBox energyCard = createIndicatorCard("ÉNERGIE NETTE", lblBilanKw,
                "Production solaire − recharge VE", "indicator-energy");

        lblReserveEau = new Label("—");
        VBox waterCard = createIndicatorCard("RÉSERVE HYDRIQUE", lblReserveEau,
                "Volume d'eau pluviale valorisée", "indicator-water");

<<<<<<< HEAD
        // Graphique énergétique et journal des alertes
        HBox middleRow = new HBox(20);
        middleRow.setAlignment(Pos.TOP_LEFT);
=======
        lblEquipements = new Label("—");
        VBox equipmentCard = createIndicatorCard("ÉQUIPEMENTS ACTIFS", lblEquipements,
                "État du parc urbain connecté", "indicator-equipment");

        indicators.getChildren().addAll(energyCard, waterCard, equipmentCard);
        overview.getChildren().addAll(scoreCard, indicators);

        // Zone d'analyse : graphique à gauche, alertes à droite
        HBox analysis = new HBox(16);
        analysis.setAlignment(Pos.TOP_LEFT);
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d

        VBox chartCard = new VBox(12);
        chartCard.getStyleClass().add("dashboard-panel");
        HBox.setHgrow(chartCard, Priority.ALWAYS);

        HBox chartHeader = new HBox(10);
        chartHeader.setAlignment(Pos.CENTER_LEFT);
        VBox chartTitles = new VBox(4);
        Label chartTitle = new Label("Équilibre énergétique");
        chartTitle.getStyleClass().add("dashboard-panel-title");
        Label chartSubtitle = new Label("Production solaire et consommation des bornes VE");
        chartSubtitle.getStyleClass().add("dashboard-panel-subtitle");
        chartTitles.getChildren().addAll(chartTitle, chartSubtitle);
        chartHeader.getChildren().add(chartTitles);

        pieEnergie = new PieChart();
        pieEnergie.setLabelsVisible(true);
        pieEnergie.setLegendVisible(true);
        pieEnergie.setStartAngle(90);
        pieEnergie.setClockwise(true);
        pieEnergie.setPrefHeight(300);
        pieEnergie.setMinHeight(260);
        chartCard.getChildren().addAll(chartHeader, pieEnergie);

        VBox alertCard = new VBox(13);
        alertCard.getStyleClass().add("dashboard-panel");
        alertCard.setPrefWidth(390);
        alertCard.setMinWidth(320);

        HBox alertHeader = new HBox(10);
        alertHeader.setAlignment(Pos.CENTER_LEFT);
        VBox alertTitles = new VBox(4);
        Label alertTitle = new Label("Alertes & vigilance");
        alertTitle.getStyleClass().add("dashboard-panel-title");
        Label alertSubtitle = new Label("Événements récents et équipements à surveiller");
        alertSubtitle.getStyleClass().add("dashboard-panel-subtitle");
        alertTitles.getChildren().addAll(alertTitle, alertSubtitle);
        HBox.setHgrow(alertTitles, Priority.ALWAYS);

        lblAlertesCount = new Label("0");
        lblAlertesCount.getStyleClass().add("dashboard-alert-count");
        alertHeader.getChildren().addAll(alertTitles, lblAlertesCount);

        boxAlertesList = new VBox(9);
        alertCard.getChildren().addAll(alertHeader, boxAlertesList);
        analysis.getChildren().addAll(chartCard, alertCard);

        root.getChildren().addAll(header, overview, analysis);
        setContent(root);
        refresh();
    }

<<<<<<< HEAD
    // Crée une carte indicateur (KPI)
    private VBox createKpiCard(String titre, Label valLabel, String desc, ProgressBar extraBar) {
        VBox card = new VBox(8);
        card.getStyleClass().add("kpi-card");
        Label lblT = new Label(titre);
        lblT.getStyleClass().add("kpi-title");
        Label lblD = new Label(desc);
        lblD.getStyleClass().add("kpi-desc");
        card.getChildren().addAll(lblT, valLabel, lblD);
        if (extraBar != null) {
            card.getChildren().add(extraBar);
        }
=======
    private VBox createIndicatorCard(String title, Label value, String description, String colorClass) {
        VBox card = new VBox(6);
        card.getStyleClass().addAll("dashboard-indicator-card", colorClass);

        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("dashboard-indicator-title");
        value.getStyleClass().add("dashboard-indicator-value");
        Label lblDescription = new Label(description);
        lblDescription.getStyleClass().add("dashboard-indicator-description");
        lblDescription.setWrapText(true);

        card.getChildren().addAll(lblTitle, value, lblDescription);
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d
        return card;
    }

    // Actualise les valeurs et graphiques depuis le quartier
    public void refresh() {
        double score = quartier.getEquipements().isEmpty() ? 0.0 : quartier.getEcoScore();
        lblEcoScore.setText(String.format("%.1f", score));

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(barEcoScore.progressProperty(), 0)),
                new KeyFrame(Duration.millis(650), new KeyValue(barEcoScore.progressProperty(), score / 100.0))
        );
        timeline.play();

        double bilanKw = quartier.calculerBilanElectriqueKw();
        lblBilanKw.setText(String.format("%+.1f kW", bilanKw));

        double reserveLitres = quartier.calculerReserveHydriqueLitres();
        lblReserveEau.setText(String.format("%,.0f L", reserveLitres));

<<<<<<< HEAD
        List<EquipementUrbain> equipements = quartier.getEquipements();
        List<EquipementUrbain> degrades = quartier.listerEquipementsDegrades();
        lblAlertesActives.setText(equipements.size() + " actifs (" + degrades.size() + " dégradé)");

        // Calcul polymorphique de la production et consommation
        double prodSolaire = 0.0;
        double consoBornes = 0.0;
        for (int i = 0; i < equipements.size(); i++) {
            EquipementUrbain eq = equipements.get(i);
            if (eq instanceof EquipementEnergetique) {
                double bilan = ((EquipementEnergetique) eq).calculerBilanEnergetique();
                if (bilan > 0) {
                    prodSolaire += bilan;
                } else if (bilan < 0) {
                    consoBornes += Math.abs(bilan);
                }
            }
        }
=======
        long totalEquipements = quartier.getEquipements().size();
        long actifs = quartier.getEquipements().stream().filter(EquipementUrbain::isActif).count();
        long degrades = quartier.listerEquipementsDegrades().size();
        lblEquipements.setText(actifs + " / " + totalEquipements);

        // Données réelles du modèle pour le graphique énergétique
        double productionSolaire = quartier.getEquipements().stream()
                .filter(e -> e instanceof OmbriereSolaire)
                .mapToDouble(e -> ((OmbriereSolaire) e).getFluxActuelKw())
                .sum();
        double consommationBornes = quartier.getEquipements().stream()
                .filter(e -> e instanceof BorneRecharge)
                .mapToDouble(e -> ((BorneRecharge) e).getFluxActuelKw())
                .sum();
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d

        pieEnergie.setData(FXCollections.observableArrayList(
                new PieChart.Data("Solaire : " + String.format("%.1f kW", productionSolaire), Math.max(0.1, productionSolaire)),
                new PieChart.Data("Bornes VE : " + String.format("%.1f kW", consommationBornes), Math.max(0.1, consommationBornes))
        ));

<<<<<<< HEAD
        // Affichage des 3 dernières alertes
        boxAlertesList.getChildren().clear();
        List<AlerteUrbaine> alertes = quartier.getAlertes();
        int debut = Math.max(0, alertes.size() - 3);
        for (int i = alertes.size() - 1; i >= debut; i--) {
            AlerteUrbaine a = alertes.get(i);
            HBox item = new HBox(10);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add(a.estCritique() ? "alert-item-critical" : "alert-item-info");

            Label badge = new Label("Niv. " + a.getNiveauGravite());
            badge.getStyleClass().add(a.estCritique() ? "badge-danger" : "badge-success");

            Label txt = new Label(a.getTypeCrise().name() + " (" + a.getIdAlerte() + ")");
            txt.getStyleClass().add("alert-text");

            item.getChildren().addAll(badge, txt);
            boxAlertesList.getChildren().add(item);
        }

        // Affichage des équipements dégradés (< 50%)
        for (int i = 0; i < degrades.size(); i++) {
            EquipementUrbain deg = degrades.get(i);
            HBox item = new HBox(10);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("alert-item-warning");

            Label badge = new Label("SANTÉ " + String.format("%.0f%%", deg.getEtatSante()));
            badge.getStyleClass().add("badge-warning");

            Label txt = new Label(deg.getNom() + " — Maintenance requise");
            txt.getStyleClass().add("alert-text");

            item.getChildren().addAll(badge, txt);
            boxAlertesList.getChildren().add(item);
        }

        FadeTransition ft = new FadeTransition(Duration.millis(300), this.getContent());
        ft.setFromValue(0.88);
        ft.setToValue(1.0);
        ft.play();
=======
        // Alertes récentes et équipements dégradés
        boxAlertesList.getChildren().clear();
        int alertesAffichees = 0;
        for (int i = quartier.getAlertes().size() - 1;
             i >= 0 && alertesAffichees < 3; i--) {
            AlerteUrbaine alerte = quartier.getAlertes().get(i);
            HBox item = new HBox(9);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add(alerte.estCritique()
                    ? "dashboard-alert-critical" : "dashboard-alert-normal");

            Label badge = new Label("NIV. " + alerte.getNiveauGravite());
            badge.getStyleClass().add(alerte.estCritique()
                    ? "dashboard-badge-critical" : "dashboard-badge-normal");
            Label description = new Label(alerte.getTypeCrise().name().replace('_', ' '));
            description.getStyleClass().add("dashboard-alert-text");
            description.setWrapText(true);
            item.getChildren().addAll(badge, description);
            boxAlertesList.getChildren().add(item);
            alertesAffichees++;
        }

        if (totalEquipements == 0) {
            Label empty = new Label("Aucun équipement enregistré dans ce quartier.");
            empty.getStyleClass().add("dashboard-empty-text");
            empty.setWrapText(true);
            boxAlertesList.getChildren().add(empty);
        }

        for (EquipementUrbain equipement : quartier.listerEquipementsDegrades()) {
            HBox item = new HBox(9);
            item.setAlignment(Pos.CENTER_LEFT);
            item.getStyleClass().add("dashboard-alert-warning");

            Label badge = new Label(String.format("%.0f%%", equipement.getEtatSante()));
            badge.getStyleClass().add("dashboard-badge-warning");
            Label description = new Label(equipement.getNom() + " — maintenance requise");
            description.getStyleClass().add("dashboard-alert-text");
            description.setWrapText(true);
            item.getChildren().addAll(badge, description);
            boxAlertesList.getChildren().add(item);
        }

        int alertCount = quartier.getAlertes().size() + (int) degrades;
        lblAlertesCount.setText(String.valueOf(alertCount));
>>>>>>> 403e0b27b62de7d0a7ef27b80a18d683caefbb2d
    }
}
