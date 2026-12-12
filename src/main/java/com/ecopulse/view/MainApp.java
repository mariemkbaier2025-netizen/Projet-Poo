package com.ecopulse.view;

import com.ecopulse.models.Citoyen;
import com.ecopulse.models.Quartier;
import com.ecopulse.service.EcoPulseDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.util.UUID;

public class MainApp extends Application {

    private Quartier quartier;
    private Citoyen citoyenConnecte;
    private boolean modeGestionnaire = true;
    private final EcoPulseDAO ecoPulseDAO = new EcoPulseDAO();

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

        // Barre latérale de navigation + formulaire Admin BD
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
        VBox nav = new VBox(8);
        nav.getStyleClass().add("sidebar");
        nav.setPadding(new Insets(18, 14, 18, 14));
        nav.setPrefWidth(255);

        Label menuHeader = new Label("NAVIGATION SYSTÈME");
        menuHeader.getStyleClass().add("sidebar-header");

        Button btnDash = createNavButton("Tableau de Bord", () -> rootLayout.setCenter(dashboardView));
        Button btnEnergie = createNavButton("Énergie & Bornes VE", () -> rootLayout.setCenter(energieView));
        Button btnEau = createNavButton("Eau & Majels", () -> rootLayout.setCenter(eauView));
        Button btnSimul = createNavButton("Simulateur Crises", () -> rootLayout.setCenter(simulationView));
        Button btnMaint = createNavButton("Parc & Maintenance", () -> rootLayout.setCenter(maintenanceView));
        Button btnCitoyen = createNavButton("Engagement Citoyen", () -> rootLayout.setCenter(citoyenView));

        // --- SECTION ADMIN : AJOUT D'UN CITOYEN (ID AUTO + VALIDATIONS) ---
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label adminHeader = new Label("ADMIN • NOUVEAU CITOYEN");
        adminHeader.getStyleClass().add("sidebar-header");

        TextField txtNomCitoyen = new TextField();
        txtNomCitoyen.setPromptText("Nom complet (ex: Sami Khelifi)");

        TextField txtEmailCitoyen = new TextField();
        txtEmailCitoyen.setPromptText("Email (ex: sami@mail.tn)");

        Button btnAjouterCitoyen = new Button("+ Ajouter Citoyen");
        btnAjouterCitoyen.getStyleClass().add("btn-primary");
        btnAjouterCitoyen.setMaxWidth(Double.MAX_VALUE);

        Label lblStatutBd = new Label();
        lblStatutBd.setWrapText(true);
        lblStatutBd.setStyle("-fx-font-size: 11px;");

        btnAjouterCitoyen.setOnAction(e -> {
            String nom = txtNomCitoyen.getText().trim();
            String email = txtEmailCitoyen.getText().trim().toLowerCase();

            // 1. Validation du nom complet (minimum 3 caractères, lettres/espaces/tirets)
            if (nom.length() < 3 || !nom.matches("^[\\p{L}][\\p{L} '-]{1,58}[\\p{L}]$")) {
                lblStatutBd.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef5350;");
                lblStatutBd.setText("Nom invalide (min. 3 lettres, sans chiffres).");
                return;
            }

            // 2. Validation stricte du format de l'email
            if (email.isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                lblStatutBd.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef5350;");
                lblStatutBd.setText("Format email invalide (ex: nom@domaine.tn).");
                return;
            }

            // 3. Vérification de l'unicité de l'email
            boolean emailExiste = quartier.getCitoyens().stream()
                    .anyMatch(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email));
            if (emailExiste) {
                lblStatutBd.setStyle("-fx-font-size: 11px; -fx-text-fill: #ef5350;");
                lblStatutBd.setText("Erreur : cet email est déjà utilisé.");
                return;
            }

            // 4. Génération automatique d'un ID unique (CIT-XXX)
            String idGenere = genererIdCitoyenUnique();

            // 5. Ajout en mémoire dans le quartier
            Citoyen nouveau = new Citoyen(idGenere, nom, email, 0);
            quartier.getCitoyens().add(nouveau);

            // 6. Sauvegarde dans MySQL via EcoPulseDAO
            try {
                ecoPulseDAO.ajouterCitoyen(idGenere, nom, 0);
                lblStatutBd.setStyle("-fx-font-size: 11px; -fx-text-fill: #66bb6a;");
                lblStatutBd.setText("Ajouté (" + idGenere + ") & sauvé en MySQL !");
            } catch (SQLException ex) {
                lblStatutBd.setStyle("-fx-font-size: 11px; -fx-text-fill: #ffa726;");
                lblStatutBd.setText("Ajouté (" + idGenere + ") en mémoire (MySQL arrêté).");
            }

            txtNomCitoyen.clear();
            txtEmailCitoyen.clear();
            rafraichirToutesLesVues();
        });

        nav.getChildren().addAll(
                menuHeader, btnDash, btnEnergie, btnEau, btnSimul, btnMaint, btnCitoyen,
                spacer, new Separator(), adminHeader, txtNomCitoyen, txtEmailCitoyen, btnAjouterCitoyen, lblStatutBd
        );
        return nav;
    }

    /**
     * Génère automatiquement un identifiant unique de type CIT-105, CIT-106...
     * en vérifiant que l'ID n'existe ni en mémoire ni dans la liste actuelle.
     */
    private String genererIdCitoyenUnique() {
        int maxNum = 100;
        for (Citoyen c : quartier.getCitoyens()) {
            String id = c.getIdCitoyen();
            if (id != null && id.startsWith("CIT-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        String candidat;
        do {
            maxNum++;
            candidat = "CIT-" + maxNum;
        } while (idExisteDeja(candidat));

        return candidat;
    }

    private boolean idExisteDeja(String idRecherche) {
        return quartier.getCitoyens().stream()
                .anyMatch(c -> idRecherche.equalsIgnoreCase(c.getIdCitoyen()));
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