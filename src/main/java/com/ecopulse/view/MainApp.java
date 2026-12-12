package com.ecopulse.view;

import com.ecopulse.models.Citoyen;
import com.ecopulse.models.Quartier;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    private Quartier quartier;
    private Citoyen citoyenConnecte;
    private boolean modeGestionnaire = true;

    private BorderPane rootLayout;
    private VBox sidebar;
    private Label lblRoleActif;
    private Label lblHeaderEcoPoints;

    private DashboardView dashboardView;
    private EnergieView energieView;
    private EauView eauView;
    private MaintenanceView maintenanceView;
    private SimulationView simulationView;
    private CitoyenView citoyenView;

    @Override
    public void start(Stage primaryStage) {
        // Chargement du jeu de données initial exact du Centre Urbain Nord
        this.quartier = Quartier.initialiserDonneesCentreUrbainNord();
        this.citoyenConnecte = quartier.getCitoyens().get(0); // Amine Ben Ali (CIT-104)

        rootLayout = new BorderPane();
        rootLayout.getStyleClass().add("app-root");

        // Initialisation des 6 vues
        dashboardView = new DashboardView(quartier);
        energieView = new EnergieView(quartier, this::rafraichirToutesLesVues);
        eauView = new EauView(quartier, this::rafraichirToutesLesVues);
        maintenanceView = new MaintenanceView(quartier, this::rafraichirToutesLesVues);
        simulationView = new SimulationView(quartier, this::rafraichirToutesLesVues);
        citoyenView = new CitoyenView(quartier, citoyenConnecte, this::rafraichirToutesLesVues);

        // Bandeau supérieur d'authentification rapide & bascule de rôle
        HBox topBar = buildTopBar();
        rootLayout.setTop(topBar);

        // Barre latérale de navigation
        sidebar = buildSidebar();
        rootLayout.setLeft(sidebar);

        // Vue par défaut
        rootLayout.setCenter(dashboardView);

        Scene scene = new Scene(rootLayout, 1340, 820);
        URL cssUrl = getClass().getResource("/com/ecopulse/view/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("ECOCITY : EcoPulse — Pilotage Intelligent Centre Urbain Nord (Tunis)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(16);
        topBar.getStyleClass().add("top-bar");
        topBar.setPadding(new Insets(12, 24, 12, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("ECOCITY : EcoPulse");
        brand.getStyleClass().add("brand-logo");

        Label cityTag = new Label("TUNIS • CENTRE URBAIN NORD");
        cityTag.getStyleClass().add("badge-success");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblHeaderEcoPoints = new Label();
        lblHeaderEcoPoints.getStyleClass().add("badge-warning");
        updateCitizenHeaderBadge();

        lblRoleActif = new Label("Profil : Gestionnaire Municipal");
        lblRoleActif.getStyleClass().add("role-label");

        Button btnRoleGestionnaire = new Button("Accès Gestionnaire Municipal");
        btnRoleGestionnaire.getStyleClass().add("btn-primary");
        btnRoleGestionnaire.setOnAction(e -> basculerRole(true));

        Button btnRoleCitoyen = new Button("Espace Citoyen (Amine Ben Ali)");
        btnRoleCitoyen.getStyleClass().add("btn-cyan");
        btnRoleCitoyen.setOnAction(e -> basculerRole(false));

        topBar.getChildren().addAll(brand, cityTag, spacer, lblHeaderEcoPoints, lblRoleActif, btnRoleGestionnaire, btnRoleCitoyen);
        return topBar;
    }

    private VBox buildSidebar() {
        VBox nav = new VBox(10);
        nav.getStyleClass().add("sidebar");
        nav.setPadding(new Insets(20, 14, 20, 14));
        nav.setPrefWidth(235);

        Label menuHeader = new Label("NAVIGATION SYSTÈME");
        menuHeader.getStyleClass().add("sidebar-header");

        Button btnDash = createNavButton("Tableau de Bord", () -> rootLayout.setCenter(dashboardView));
        Button btnEnergie = createNavButton("Énergie & Bornes VE", () -> rootLayout.setCenter(energieView));
        Button btnEau = createNavButton("Eau & Majels", () -> rootLayout.setCenter(eauView));
        Button btnSimul = createNavButton("Simulateur Crises", () -> rootLayout.setCenter(simulationView));
        Button btnMaint = createNavButton("Parc & Maintenance", () -> rootLayout.setCenter(maintenanceView));
        Button btnCitoyen = createNavButton("Engagement Citoyen", () -> rootLayout.setCenter(citoyenView));

        nav.getChildren().addAll(menuHeader, btnDash, btnEnergie, btnEau, btnSimul, btnMaint, btnCitoyen);
        return nav;
    }

    private Button createNavButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> {
            rafraichirToutesLesVues();
            action.run();
        });
        return btn;
    }

    private void basculerRole(boolean versGestionnaire) {
        this.modeGestionnaire = versGestionnaire;
        if (versGestionnaire) {
            lblRoleActif.setText("Profil : Gestionnaire Municipal");
            sidebar.setVisible(true);
            sidebar.setManaged(true);
            rafraichirToutesLesVues();
            rootLayout.setCenter(dashboardView);
        } else {
            lblRoleActif.setText("Profil : Citoyen (" + citoyenConnecte.getNomComplet() + ")");
            sidebar.setVisible(false);
            sidebar.setManaged(false);
            citoyenView.refresh();
            rootLayout.setCenter(citoyenView);
        }
    }

    private void rafraichirToutesLesVues() {
        updateCitizenHeaderBadge();
        dashboardView.refresh();
        energieView.refresh();
        eauView.refresh();
        maintenanceView.refresh();
        citoyenView.refresh();
    }

    private void updateCitizenHeaderBadge() {
        lblHeaderEcoPoints.setText(citoyenConnecte.getNomComplet() + " : "
                + citoyenConnecte.getSoldeEcoPoints() + " EcoPoints (" + citoyenConnecte.getBadgeEcologique() + ")");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
