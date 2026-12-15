package com.ecopulse.view;

import com.ecopulse.models.AlerteUrbaine;
import com.ecopulse.models.EquipementEnergetique;
import com.ecopulse.models.EquipementUrbain;
import com.ecopulse.models.Quartier;
import javafx.animation.FadeTransition;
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
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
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
    private Label lblAlertesActives;
    private PieChart pieEnergie;
    private VBox boxAlertesList;

    public DashboardView(Quartier quartier) {
        this.quartier = quartier;
        setFitToWidth(true);
        getStyleClass().add("main-scroll");

        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("view-container");

        // En-tête de la page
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

        lblEcoScore = new Label();
        lblEcoScore.getStyleClass().add("kpi-value-emerald");
        barEcoScore = new ProgressBar(0);
        barEcoScore.setMaxWidth(Double.MAX_VALUE);
        barEcoScore.getStyleClass().add("eco-progress");
        VBox cardScore = createKpiCard("INDICE ECOSCORE GLOBAL", lblEcoScore, "Performance durable du quartier", barEcoScore);

        lblBilanKw = new Label();
        lblBilanKw.getStyleClass().add("kpi-value-amber");
        VBox cardKw = createKpiCard("BILAN ÉLECTRIQUE NET", lblBilanKw, "Production Solaire − Recharge VE", null);

        lblReserveEau = new Label();
        lblReserveEau.getStyleClass().add("kpi-value-cyan");
        VBox cardEau = createKpiCard("RÉSERVE HYDRIQUE MAJELS", lblReserveEau, "Eau pluviale valorisée (Litres)", null);

        lblAlertesActives = new Label();
        lblAlertesActives.getStyleClass().add("kpi-value-rose");
        VBox cardAlertes = createKpiCard("INFRASTRUCTURES & ALERTES", lblAlertesActives, "Équipements actifs / dégradés", null);

        kpiGrid.add(cardScore, 0, 0);
        kpiGrid.add(cardKw, 1, 0);
        kpiGrid.add(cardEau, 2, 0);
        kpiGrid.add(cardAlertes, 3, 0);

        // Graphique énergétique et journal des alertes
        HBox middleRow = new HBox(20);
        middleRow.setAlignment(Pos.TOP_LEFT);

        VBox chartCard = new VBox(12);
        chartCard.getStyleClass().add("card");
        HBox.setHgrow(chartCard, Priority.ALWAYS);
        Label chartTitle = new Label("Répartition Énergétique du Quartier (kW)");
        chartTitle.getStyleClass().add("card-title");
        pieEnergie = new PieChart();
        pieEnergie.setLabelsVisible(true);
        pieEnergie.setPrefHeight(290);
        chartCard.getChildren().addAll(chartTitle, pieEnergie);

        VBox alertCard = new VBox(12);
        alertCard.getStyleClass().add("card");
        alertCard.setPrefWidth(430);
        Label alertTitle = new Label("Journal des Alertes & Points de Vigilance");
        alertTitle.getStyleClass().add("card-title");
        boxAlertesList = new VBox(10);
        alertCard.getChildren().addAll(alertTitle, boxAlertesList);

        middleRow.getChildren().addAll(chartCard, alertCard);

        root.getChildren().addAll(header, kpiGrid, middleRow);
        setContent(root);
        refresh();
    }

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
        return card;
    }

    // Actualise les valeurs et graphiques depuis le quartier
    public void refresh() {
        double score = quartier.getEcoScore();
        lblEcoScore.setText(String.format("%.1f / 100", score));

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(barEcoScore.progressProperty(), 0)),
                new KeyFrame(Duration.millis(650), new KeyValue(barEcoScore.progressProperty(), score / 100.0))
        );
        timeline.play();

        double bilanKw = quartier.calculerBilanElectriqueKw();
        lblBilanKw.setText(String.format("%+.1f kW", bilanKw));

        double reserveLitres = quartier.calculerReserveHydriqueLitres();
        lblReserveEau.setText(String.format("%,.0f L", reserveLitres));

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

        pieEnergie.setData(FXCollections.observableArrayList(
                new PieChart.Data(String.format("Production Solaire (%.1f kW)", prodSolaire), Math.max(0.1, prodSolaire)),
                new PieChart.Data(String.format("Consommation Bornes VE (%.1f kW)", consoBornes), Math.max(0.1, consoBornes))
        ));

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
    }
}