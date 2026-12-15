package com.ecopulse.view;

import com.ecopulse.exceptions.DonneeInvalideException;
import com.ecopulse.models.Citoyen;
import com.ecopulse.models.Quartier;
import com.ecopulse.service.EcoPulseDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


 // Classe principale JavaFX : gère la connexion par rôle et la navigation entre les vues.
 
public class MainApp extends Application {

    private static final String MOT_DE_PASSE_ADMIN = "admin123";

    private Quartier quartier;
    private Citoyen citoyenConnecte;
    private String nomGestionnaireConnecte = "";
    private boolean modeGestionnaire = false;
    private final EcoPulseDAO ecoPulseDAO = new EcoPulseDAO();

    private Stage primaryStage;
    private BorderPane rootLayout;
    private VBox sidebar;
    private Label lblRoleActif;
    private Label lblHeaderEcoPoints;
    private final List<Button> navButtons = new ArrayList<>();

    private DashboardView dashboardView;
    private EnergieView energieView;
    private EauView eauView;
    private MaintenanceView maintenanceView;
    private SimulationView simulationView;
    private CitoyenView citoyenView;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.quartier = Quartier.initialiserDonneesCentreUrbainNord();

        // Chargement des citoyens enregistrés dans MySQL
        try {
            List<Citoyen> citoyensBd = ecoPulseDAO.chargerCitoyens();
            for (int i = 0; i < citoyensBd.size(); i++) {
                this.quartier.chargerCitoyenDepuisBd(citoyensBd.get(i));
            }
        } catch (SQLException e) {
            System.err.println("Chargement MySQL impossible au démarrage : " + e.getMessage());
        }

        afficherEcranConnexion();
    }

    // Écran de connexion (Espace Citoyen vs Gestionnaire Municipal)
    private void afficherEcranConnexion() {
        VBox page = new VBox();
        page.setAlignment(Pos.CENTER);
        page.setStyle("-fx-background-color: #F3F4F6;");
        page.setPadding(new Insets(32));

        VBox card = new VBox(16);
        card.setMaxWidth(420);
        card.setPadding(new Insets(28));
        card.getStyleClass().add("card");

        Label titre = new Label("ECOCITY : EcoPulse");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: 700; -fx-text-fill: #111827;");

        Label sousTitre = new Label("Centre Urbain Nord — Portail d'accès");
        sousTitre.getStyleClass().add("subtitle");

        ToggleGroup groupeRole = new ToggleGroup();
        RadioButton rbCitoyen = new RadioButton("Espace Citoyen");
        rbCitoyen.setToggleGroup(groupeRole);
        rbCitoyen.setSelected(true);

        RadioButton rbGestionnaire = new RadioButton("Gestionnaire Municipal");
        rbGestionnaire.setToggleGroup(groupeRole);

        HBox choixRole = new HBox(20, rbCitoyen, rbGestionnaire);
        choixRole.setPadding(new Insets(6, 0, 6, 0));

        Label lblNom = new Label("Nom complet");
        TextField txtNom = new TextField();
        txtNom.setPromptText("Entrez votre nom et prénom");

        Label lblEmailOuMdp = new Label("Adresse email");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("exemple@domaine.tn");

        PasswordField txtMotDePasse = new PasswordField();
        txtMotDePasse.setPromptText("Mot de passe administrateur (admin123)");
        txtMotDePasse.setVisible(false);
        txtMotDePasse.setManaged(false);

        // Bascule entre champ Email et Mot de passe
        groupeRole.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean isAdmin = (newVal == rbGestionnaire);
            lblEmailOuMdp.setText(isAdmin ? "Mot de passe municipal" : "Adresse email");
            txtEmail.setVisible(!isAdmin);
            txtEmail.setManaged(!isAdmin);
            txtMotDePasse.setVisible(isAdmin);
            txtMotDePasse.setManaged(isAdmin);
        });

        Label lblErreur = new Label();
        lblErreur.setWrapText(true);
        lblErreur.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 12px;");

        Button btnConnexion = new Button("Accéder à l'application");
        btnConnexion.getStyleClass().add("btn-primary");
        btnConnexion.setMaxWidth(Double.MAX_VALUE);

        btnConnexion.setOnAction(e -> {
            String nomSaisi = txtNom.getText().trim();
            if (nomSaisi.length() < 3 || !nomSaisi.matches("^[\\p{L}][\\p{L} '-]{1,58}[\\p{L}]$")) {
                lblErreur.setText("Veuillez saisir un nom valide (minimum 3 lettres, sans chiffres).");
                return;
            }

            if (rbGestionnaire.isSelected()) {
                String mdp = txtMotDePasse.getText();
                if (!MOT_DE_PASSE_ADMIN.equals(mdp)) {
                    lblErreur.setText("Mot de passe gestionnaire incorrect.");
                    return;
                }
                this.modeGestionnaire = true;
                this.nomGestionnaireConnecte = nomSaisi;
                this.citoyenConnecte = null;
                ouvrirApplicationPrincipale();
            } else {
                String emailSaisi = txtEmail.getText().trim().toLowerCase();
                try {
                    Optional<Citoyen> existant = quartier.rechercherCitoyenParEmail(emailSaisi);
                    if (existant.isPresent()) {
                        this.citoyenConnecte = existant.get();
                        this.citoyenConnecte.setNomComplet(nomSaisi);
                    } else {
                        Citoyen nouveau = quartier.inscrireCitoyen(nomSaisi, emailSaisi);
                        this.citoyenConnecte = nouveau;
                        try {
                            ecoPulseDAO.ajouterCitoyen(nouveau);
                        } catch (SQLException ex) {
                            System.err.println("Erreur insertion MySQL (connexion) : " + ex.getMessage());
                        }
                    }
                    this.modeGestionnaire = false;
                    ouvrirApplicationPrincipale();
                } catch (DonneeInvalideException ex) {
                    lblErreur.setText(ex.getMessage());
                }
            }
        });

        card.getChildren().addAll(
                titre, sousTitre, new Separator(),
                choixRole, lblNom, txtNom, lblEmailOuMdp, txtEmail, txtMotDePasse,
                lblErreur, btnConnexion
        );
        page.getChildren().add(card);

        Scene scene = new Scene(page, 1340, 820);
        appliquerCss(scene);
        primaryStage.setTitle("ECOCITY : EcoPulse — Connexion");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Ouvre l'interface principale selon le rôle connecté
    private void ouvrirApplicationPrincipale() {
        rootLayout = new BorderPane();
        rootLayout.getStyleClass().add("app-root");

        Citoyen profilVueCitoyen = (citoyenConnecte != null)
                ? citoyenConnecte
                : new Citoyen("ADM-01", nomGestionnaireConnecte, "admin@ecopulse.tn", 0);

        dashboardView = new DashboardView(quartier);
        energieView = new EnergieView(quartier, this::rafraichirToutesLesVues);
        eauView = new EauView(quartier, this::rafraichirToutesLesVues);
        maintenanceView = new MaintenanceView(quartier, this::rafraichirToutesLesVues);
        simulationView = new SimulationView(quartier, this::rafraichirToutesLesVues);
        citoyenView = new CitoyenView(quartier, profilVueCitoyen, this::rafraichirToutesLesVues);

        rootLayout.setTop(buildTopBar());

        if (modeGestionnaire) {
            sidebar = buildSidebar();
            rootLayout.setLeft(sidebar);
            rootLayout.setCenter(dashboardView);
        } else {
            rootLayout.setLeft(null);
            citoyenView.refresh();
            rootLayout.setCenter(citoyenView);
        }

        Scene scene = new Scene(rootLayout, 1340, 820);
        appliquerCss(scene);

        primaryStage.setTitle("ECOCITY : EcoPulse — Centre Urbain Nord");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Barre supérieure (titre, profil actif, déconnexion)
    private HBox buildTopBar() {
        HBox topBar = new HBox(14);
        topBar.getStyleClass().add("top-bar");
        topBar.setPadding(new Insets(12, 24, 12, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label brand = new Label("ECOCITY : EcoPulse");
        brand.getStyleClass().add("brand-logo");

        Label cityTag = new Label("Tunis • Centre Urbain Nord");
        cityTag.getStyleClass().add("badge-success");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblHeaderEcoPoints = new Label();
        lblHeaderEcoPoints.getStyleClass().add("badge-warning");

        lblRoleActif = new Label();
        lblRoleActif.getStyleClass().add("role-label");

        if (modeGestionnaire) {
            lblHeaderEcoPoints.setVisible(false);
            lblHeaderEcoPoints.setManaged(false);
            lblRoleActif.setText("Gestionnaire : " + nomGestionnaireConnecte);
        } else {
            updateCitizenHeaderBadge();
            lblRoleActif.setText("Citoyen : " + citoyenConnecte.getNomComplet());
        }

        Button btnDeconnexion = new Button("Changer de profil / Déconnexion");
        btnDeconnexion.getStyleClass().add("btn-secondary");
        btnDeconnexion.setOnAction(e -> afficherEcranConnexion());

        topBar.getChildren().addAll(brand, cityTag, spacer, lblHeaderEcoPoints, lblRoleActif, btnDeconnexion);
        return topBar;
    }

    // Menu latéral du gestionnaire et ajout rapide d'un citoyen
    private VBox buildSidebar() {
        VBox nav = new VBox(6);
        nav.getStyleClass().add("sidebar");
        nav.setPadding(new Insets(18, 14, 18, 14));
        nav.setPrefWidth(250);
        navButtons.clear();

        Label menuHeader = new Label("NAVIGATION");
        menuHeader.getStyleClass().add("sidebar-header");

        Button btnDash = createNavButton("Vue d'ensemble", () -> rootLayout.setCenter(dashboardView));
        Button btnEnergie = createNavButton("Énergie & Bornes VE", () -> rootLayout.setCenter(energieView));
        Button btnEau = createNavButton("Eau & Majels", () -> rootLayout.setCenter(eauView));
        Button btnSimul = createNavButton("Simulateur Crises", () -> rootLayout.setCenter(simulationView));
        Button btnMaint = createNavButton("Parc & Maintenance", () -> rootLayout.setCenter(maintenanceView));
        Button btnCitoyen = createNavButton("Suivi Citoyens", () -> rootLayout.setCenter(citoyenView));

        btnDash.getStyleClass().add("nav-btn-active");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Formulaire d'inscription citoyen en base MySQL
        VBox adminCard = new VBox(8);
        adminCard.setPadding(new Insets(12));
        adminCard.setStyle("-fx-background-color: #F9FAFB; -fx-background-radius: 6; -fx-border-color: #E5E7EB; -fx-border-radius: 6;");

        Label adminHeader = new Label("AJOUTER UN CITOYEN");
        adminHeader.getStyleClass().add("sidebar-header");

        TextField txtNomCitoyen = new TextField();
        txtNomCitoyen.setPromptText("Nom complet");

        TextField txtEmailCitoyen = new TextField();
        txtEmailCitoyen.setPromptText("Adresse email");

        Button btnAjouterCitoyen = new Button("Enregistrer");
        btnAjouterCitoyen.getStyleClass().add("btn-primary");
        btnAjouterCitoyen.setMaxWidth(Double.MAX_VALUE);

        Label lblStatutBd = new Label();
        lblStatutBd.setWrapText(true);
        lblStatutBd.setStyle("-fx-font-size: 11.5px;");

        btnAjouterCitoyen.setOnAction(e -> {
            try {
                Citoyen nouveau = quartier.inscrireCitoyen(txtNomCitoyen.getText(), txtEmailCitoyen.getText());
                try {
                    ecoPulseDAO.ajouterCitoyen(nouveau);
                    lblStatutBd.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #15803D;");
                    lblStatutBd.setText("Enregistré (" + nouveau.getIdCitoyen() + ") dans MySQL.");
                } catch (SQLException ex) {
                    lblStatutBd.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #B45309;");
                    lblStatutBd.setText("Local (" + nouveau.getIdCitoyen() + ") — Erreur SQL : " + ex.getMessage());
                }
                txtNomCitoyen.clear();
                txtEmailCitoyen.clear();
                rafraichirToutesLesVues();
            } catch (DonneeInvalideException ex) {
                lblStatutBd.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #B91C1C;");
                lblStatutBd.setText(ex.getMessage());
            }
        });

        adminCard.getChildren().addAll(adminHeader, txtNomCitoyen, txtEmailCitoyen, btnAjouterCitoyen, lblStatutBd);

        nav.getChildren().addAll(
                menuHeader, btnDash, btnEnergie, btnEau, btnSimul, btnMaint, btnCitoyen,
                spacer, adminCard
        );
        return nav;
    }

    // Crée un bouton de navigation latéral
    private Button createNavButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        navButtons.add(btn);

        btn.setOnAction(e -> {
            for (int i = 0; i < navButtons.size(); i++) {
                navButtons.get(i).getStyleClass().remove("nav-btn-active");
            }
            btn.getStyleClass().add("nav-btn-active");
            rafraichirToutesLesVues();
            action.run();
        });
        return btn;
    }

    // Actualise toutes les vues après une action
    private void rafraichirToutesLesVues() {
        if (!modeGestionnaire && citoyenConnecte != null) {
            updateCitizenHeaderBadge();
        }
        dashboardView.refresh();
        energieView.refresh();
        eauView.refresh();
        maintenanceView.refresh();
        citoyenView.refresh();
    }

    private void updateCitizenHeaderBadge() {
        if (citoyenConnecte != null) {
            lblHeaderEcoPoints.setText(citoyenConnecte.getNomComplet() + " — "
                    + citoyenConnecte.getSoldeEcoPoints() + " EcoPoints (" + citoyenConnecte.getBadgeEcologique() + ")");
        }
    }

    // Applique la feuille de style CSS
    private void appliquerCss(Scene scene) {
        URL cssUrl = getClass().getResource("/com/ecopulse/view/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}