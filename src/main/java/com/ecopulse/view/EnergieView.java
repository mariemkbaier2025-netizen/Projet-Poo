package com.ecopulse.view;

import com.ecopulse.models.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class EnergieView extends ScrollPane {

    private final Quartier quartier;
    private final Runnable onDataChanged;
    private BarChart<String, Number> barChart;
    private FlowPane cardsPane;

    public EnergieView(Quartier quartier, Runnable onDataChanged) {
        this.quartier = quartier;
        this.onDataChanged = onDataChanged;
        setFitToWidth(true);
        getStyleClass().add("main-scroll");

        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("view-container");

        Label title = new Label("Pilotage Énergétique — Ombrières Solaires & Bornes VE");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Équilibrage en temps réel du réseau micro-grid du Centre Urbain Nord");
        subtitle.getStyleClass().add("page-subtitle");

        // BarChart comparatif Production vs Consommation
        VBox chartBox = new VBox(10);
        chartBox.getStyleClass().add("card");
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Infrastructures Énergétiques");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Puissance (kW)");

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Comparatif Production Photovoltaïque vs Soutirage Bornes (kW)");
        barChart.setPrefHeight(260);
        barChart.setAnimated(false);
        chartBox.getChildren().add(barChart);

        cardsPane = new FlowPane();
        cardsPane.setHgap(18);
        cardsPane.setVgap(18);

        root.getChildren().addAll(title, subtitle, chartBox, cardsPane);
        setContent(root);
        refresh();
    }

    public void refresh() {
        barChart.getData().clear();
        XYChart.Series<String, Number> serieProd = new XYChart.Series<>();
        serieProd.setName("Production Solaire (kW)");

        XYChart.Series<String, Number> serieConso = new XYChart.Series<>();
        serieConso.setName("Consommation Bornes (kW)");

        cardsPane.getChildren().clear();

        for (EquipementUrbain eq : quartier.getEquipements()) {
            if (eq instanceof OmbriereSolaire omb) {
                serieProd.getData().add(new XYChart.Data<>(omb.getNom(), omb.getFluxActuelKw()));
                cardsPane.getChildren().add(buildOmbriereCard(omb));
            } else if (eq instanceof BorneRecharge borne) {
                serieConso.getData().add(new XYChart.Data<>(borne.getNom(), borne.getFluxActuelKw()));
                cardsPane.getChildren().add(buildBorneCard(borne));
            }
        }

        barChart.getData().addAll(serieProd, serieConso);
    }

    private VBox buildOmbriereCard(OmbriereSolaire omb) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPrefWidth(360);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label(omb.getNom() + " (" + omb.getId() + ")");
        name.getStyleClass().add("card-title");
        Label badge = new Label("SOLAIRE");
        badge.getStyleClass().add("badge-success");
        top.getChildren().addAll(name, badge);

        Label info = new Label(String.format("Production : %.1f / %.1f kW • Surface : %.0f m²\nRendement : %.0f%% • Économie : %.2f TND/j",
                omb.getFluxActuelKw(), omb.getCapaciteKw(), omb.getSurfacePanneauxM2(),
                omb.getRendementActuel() * 100, omb.calculerEconomie()));
        info.getStyleClass().add("card-body-text");

        Label lblIrr = new Label(String.format("Irradiance solaire : %.0f W/m²", omb.getIrradianceSolaire()));
        lblIrr.getStyleClass().add("kpi-desc");

        Slider sliderIrr = new Slider(100, 1000, omb.getIrradianceSolaire());
        sliderIrr.valueProperty().addListener((obs, oldV, newV) -> {
            omb.setIrradianceSolaire(newV.doubleValue());
            omb.calculerProductionKw();
            quartier.calculerEcoScore();
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });

        card.getChildren().addAll(top, info, lblIrr, sliderIrr);
        return card;
    }

    private VBox buildBorneCard(BorneRecharge borne) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPrefWidth(360);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);
        Label name = new Label(borne.getNom() + " (" + borne.getId() + ")");
        name.getStyleClass().add("card-title");
        Label badge = new Label(borne.estEnModeEco() ? "MODE ÉCO" : "PLEINE PUISSANCE");
        badge.getStyleClass().add(borne.estEnModeEco() ? "badge-success" : "badge-warning");
        top.getChildren().addAll(name, badge);

        Label info = new Label(String.format("Soutirage : %.1f / %.1f kW • Points : %d/%d occupés\nSanté : %.1f%% • Économie bridage : %.2f TND/j",
                borne.getFluxActuelKw(), borne.getCapaciteKw(), borne.getPointsOccupes(), borne.getNbPointsCharge(),
                borne.getEtatSante(), borne.calculerEconomie()));
        info.getStyleClass().add("card-body-text");

        HBox actions = new HBox(10);
        ToggleButton toggleEco = new ToggleButton(borne.estEnModeEco() ? "Désactiver Mode Éco" : "Activer Mode Éco");
        toggleEco.setSelected(borne.estEnModeEco());
        toggleEco.getStyleClass().add("btn-secondary");
        toggleEco.setOnAction(e -> {
            borne.basculerModeEco(toggleEco.isSelected());
            quartier.calculerEcoScore();
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });

        Button btnAllouer = new Button("+ Allouer VE (11 kW)");
        btnAllouer.getStyleClass().add("btn-primary");
        btnAllouer.setOnAction(e -> {
            borne.allouerCharge(11.0);
            quartier.calculerEcoScore();
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });

        actions.getChildren().addAll(toggleEco, btnAllouer);
        card.getChildren().addAll(top, info, actions);
        return card;
    }
}