package com.ecopulse.view;

import com.ecopulse.exceptions.CapaciteDepasseeException;
import com.ecopulse.exceptions.DonneeInvalideException;
import com.ecopulse.exceptions.EquipementIntrouvableException;
import com.ecopulse.models.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.UUID;

public class MaintenanceView extends ScrollPane {

    private final Quartier quartier;
    private final Runnable onDataChanged;
    private TableView<EquipementUrbain> tableEquipements;
    private TableView<InterventionMaintenance> tableInterventions;
    private Label lblStatus;

    public MaintenanceView(Quartier quartier, Runnable onDataChanged) {
        this.quartier = quartier;
        this.onDataChanged = onDataChanged;
        setFitToWidth(true);
        getStyleClass().add("main-scroll");

        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("view-container");

        Label title = new Label("Gestion du Parc Urbain & Maintenance Prédictive");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Supervision de l'état de santé (etatSante < 50%) et planification des interventions");
        subtitle.getStyleClass().add("page-subtitle");

        lblStatus = new Label();
        lblStatus.getStyleClass().add("feedback-banner");
        lblStatus.setVisible(false);

        // Formulaire ajout équipement
        HBox addBar = new HBox(10);
        addBar.getStyleClass().add("card");
        addBar.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> cbType = new ComboBox<>(FXCollections.observableArrayList(
                "OmbriereSolaire", "BorneRecharge", "MajelConnecte", "EspaceVertConnecte"
        ));
        cbType.setValue("OmbriereSolaire");

        TextField tfId = new TextField();
        tfId.setPromptText("ID (ex: OMB-03)");
        tfId.setPrefWidth(120);

        TextField tfNom = new TextField();
        tfNom.setPromptText("Nom de l'infrastructure");
        tfNom.setPrefWidth(210);

        TextField tfSante = new TextField("90.0");
        tfSante.setPromptText("Santé %");
        tfSante.setPrefWidth(90);

        Button btnAjouter = new Button("+ Ajouter au Parc");
        btnAjouter.getStyleClass().add("btn-primary");
        btnAjouter.setOnAction(e -> {
            try {
                String id = tfId.getText().trim();
                String nom = tfNom.getText().trim();
                if (nom.isEmpty()) {
                    throw new DonneeInvalideException("Le nom de l'équipement est obligatoire.");
                }
                double sante = Double.parseDouble(tfSante.getText().trim());
                if (sante < 0 || sante > 100) {
                    throw new DonneeInvalideException("L'état de santé doit être compris entre 0 et 100%.");
                }

                EquipementUrbain nouvelEq = switch (cbType.getValue()) {
                    case "OmbriereSolaire" -> new OmbriereSolaire(id, nom, "Centre Urbain Nord", true, sante, 50.0, 38.0, 250.0, 0.82, 700.0);
                    case "BorneRecharge" -> new BorneRecharge(id, nom, "Centre Urbain Nord", true, sante, 40.0, 15.0, 4, 1, true);
                    case "MajelConnecte" -> new MajelConnecte(id, nom, "Centre Urbain Nord", true, sante, 40000.0, 25000.0, "Arrosage_OK", 100.0);
                    default -> new EspaceVertConnecte(id, nom, "Centre Urbain Nord", true, sante, 1500.0, 400.0, 800.0, 42.0, true);
                };

                quartier.ajouterEquipement(nouvelEq);
                tfId.clear();
                tfNom.clear();
                afficherMessage("Équipement ajouté avec succès : " + nouvelEq.getNom(), false);
                refresh();
                if (onDataChanged != null) onDataChanged.run();
            } catch (NumberFormatException ex) {
                afficherMessage("Erreur de saisie : l'état de santé doit être numérique.", true);
            } catch (DonneeInvalideException | CapaciteDepasseeException ex) {
                afficherMessage("Exception métier : " + ex.getMessage(), true);
            }
        });

        addBar.getChildren().addAll(new Label("Nouvel équipement :"), cbType, tfId, tfNom, tfSante, btnAjouter);

        // Table des équipements
        VBox boxEq = new VBox(10);
        boxEq.getStyleClass().add("card");
        Label lblEq = new Label("Parc des Équipements Urbains");
        lblEq.getStyleClass().add("card-title");

        tableEquipements = new TableView<>();
        tableEquipements.setPrefHeight(220);

        TableColumn<EquipementUrbain, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<EquipementUrbain, String> colNom = new TableColumn<>("Infrastructure");
        colNom.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNom()));
        colNom.setPrefWidth(210);

        TableColumn<EquipementUrbain, String> colType = new TableColumn<>("Catégorie");
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClass().getSimpleName()));
        colType.setPrefWidth(160);

        TableColumn<EquipementUrbain, String> colSante = new TableColumn<>("État Santé");
        colSante.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f%%", d.getValue().getEtatSante())));

        TableColumn<EquipementUrbain, String> colEtat = new TableColumn<>("Diagnostic");
        colEtat.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().verifierMaintenance() ? "DÉGRADÉ (< 50%)" : "OPÉRATIONNEL"
        ));
        colEtat.setPrefWidth(150);

        tableEquipements.getColumns().addAll(colId, colNom, colType, colSante, colEtat);

        HBox eqActions = new HBox(10);
        Button btnDegrader = new Button("Simuler Panne (-45% Santé)");
        btnDegrader.getStyleClass().add("btn-secondary");
        btnDegrader.setOnAction(e -> {
            EquipementUrbain sel = tableEquipements.getSelectionModel().getSelectedItem();
            if (sel != null) {
                sel.setEtatSante(sel.getEtatSante() - 45.0);
                quartier.calculerEcoScore();
                refresh();
                if (onDataChanged != null) onDataChanged.run();
            }
        });

        Button btnPlanifier = new Button("Planifier Maintenance");
        btnPlanifier.getStyleClass().add("btn-primary");
        btnPlanifier.setOnAction(e -> {
            EquipementUrbain sel = tableEquipements.getSelectionModel().getSelectedItem();
            if (sel != null) {
                String idInt = "INT-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 3).toUpperCase();
                InterventionMaintenance im = new InterventionMaintenance(
                        idInt, LocalDate.now().plusDays(1),
                        "etatSante = " + String.format("%.1f%%", sel.getEtatSante()), "PLANIFIEE"
                );
                im.planifier(sel);
                quartier.getInterventions().add(im);
                afficherMessage("Intervention " + idInt + " planifiée pour " + sel.getNom(), false);
                refresh();
            }
        });

        Button btnSupprimer = new Button("Supprimer Équipement");
        btnSupprimer.getStyleClass().add("btn-danger");
        btnSupprimer.setOnAction(e -> {
            EquipementUrbain sel = tableEquipements.getSelectionModel().getSelectedItem();
            if (sel != null) {
                try {
                    quartier.supprimerEquipement(sel.getId());
                    afficherMessage("Équipement supprimé : " + sel.getId(), false);
                    refresh();
                    if (onDataChanged != null) onDataChanged.run();
                } catch (EquipementIntrouvableException ex) {
                    afficherMessage(ex.getMessage(), true);
                }
            }
        });

        eqActions.getChildren().addAll(btnDegrader, btnPlanifier, btnSupprimer);
        boxEq.getChildren().addAll(lblEq, tableEquipements, eqActions);

        // Table des interventions
        VBox boxInt = new VBox(10);
        boxInt.getStyleClass().add("card");
        Label lblInt = new Label("Interventions de Maintenance Planifiées");
        lblInt.getStyleClass().add("card-title");

        tableInterventions = new TableView<>();
        tableInterventions.setPrefHeight(180);

        TableColumn<InterventionMaintenance, String> colIntId = new TableColumn<>("ID Intervention");
        colIntId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdIntervention()));

        TableColumn<InterventionMaintenance, String> colIntEq = new TableColumn<>("Équipement");
        colIntEq.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEquipement() != null ? d.getValue().getEquipement().getNom() : "-"
        ));
        colIntEq.setPrefWidth(200);

        TableColumn<InterventionMaintenance, String> colIntDate = new TableColumn<>("Date Planifiée");
        colIntDate.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDatePlanifiee())));

        TableColumn<InterventionMaintenance, String> colIntMotif = new TableColumn<>("Motif");
        colIntMotif.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMotif()));
        colIntMotif.setPrefWidth(240);

        TableColumn<InterventionMaintenance, String> colIntStatut = new TableColumn<>("Statut");
        colIntStatut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatut()));

        tableInterventions.getColumns().addAll(colIntId, colIntEq, colIntDate, colIntMotif, colIntStatut);

        Button btnCloturer = new Button("Clôturer Intervention (Restaurer Santé 100%)");
        btnCloturer.getStyleClass().add("btn-primary");
        btnCloturer.setOnAction(e -> {
            InterventionMaintenance sel = tableInterventions.getSelectionModel().getSelectedItem();
            if (sel != null && !"CLOTUREE".equals(sel.getStatut())) {
                sel.cloturerIntervention();
                quartier.calculerEcoScore();
                afficherMessage("Intervention " + sel.getIdIntervention() + " clôturée. Santé restaurée à 100%.", false);
                refresh();
                if (onDataChanged != null) onDataChanged.run();
            }
        });

        boxInt.getChildren().addAll(lblInt, tableInterventions, btnCloturer);

        root.getChildren().addAll(title, subtitle, lblStatus, addBar, boxEq, boxInt);
        setContent(root);
        refresh();
    }

    public void refresh() {
        tableEquipements.setItems(FXCollections.observableArrayList(quartier.getEquipements()));
        tableEquipements.refresh();
        tableInterventions.setItems(FXCollections.observableArrayList(quartier.getInterventions()));
        tableInterventions.refresh();
    }

    private void afficherMessage(String msg, boolean erreur) {
        lblStatus.setText(msg);
        lblStatus.getStyleClass().setAll(erreur ? "alert-item-critical" : "feedback-banner");
        lblStatus.setVisible(true);
    }
}