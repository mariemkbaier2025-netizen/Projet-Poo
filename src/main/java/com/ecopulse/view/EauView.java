
package com.ecopulse.view;

import com.ecopulse.models.*;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.List;
import java.util.stream.Collectors;

public class EauView extends ScrollPane {

    private final Quartier quartier;
    private final Runnable onDataChanged;
    private FlowPane majelsPane;
    private FlowPane jardinsPane;
    private Label lblFeedback;

    public EauView(Quartier quartier, Runnable onDataChanged) {
        this.quartier = quartier;
        this.onDataChanged = onDataChanged;

        setFitToWidth(true);
        getStyleClass().add("main-scroll");

        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.getStyleClass().add("view-container");

        Label title = new Label(
                "Gestion Hydrique — Majels Connectés & Arrosage Intelligent"
        );
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Valorisation des eaux pluviales et irrigation goutte-à-goutte du Centre Urbain Nord"
        );
        subtitle.getStyleClass().add("page-subtitle");

        lblFeedback = new Label();
        lblFeedback.getStyleClass().add("feedback-banner");
        lblFeedback.setVisible(false);

        Label secMajel = new Label(
                "Citernes Pluviales Souterraines (Majels)"
        );
        secMajel.getStyleClass().add("section-title");

        majelsPane = new FlowPane(18, 18);

        Label secJardin = new Label(
                "Espaces Verts Connectés (Irrigation Pilotable)"
        );
        secJardin.getStyleClass().add("section-title");

        jardinsPane = new FlowPane(18, 18);

        root.getChildren().addAll(
                title,
                subtitle,
                lblFeedback,
                secMajel,
                majelsPane,
                secJardin,
                jardinsPane
        );

        setContent(root);
        refresh();
    }

    public void refresh() {

        majelsPane.getChildren().clear();
        jardinsPane.getChildren().clear();

        List<MajelConnecte> majels = quartier.getEquipements()
                .stream()
                .filter(e -> e instanceof MajelConnecte)
                .map(e -> (MajelConnecte) e)
                .collect(Collectors.toList());

        for (MajelConnecte majel : majels) {
            majelsPane.getChildren().add(
                    buildMajelCard(majel)
            );
        }

        MajelConnecte majelPrincipal =
                majels.isEmpty() ? null : majels.get(0);

        for (EquipementUrbain eq : quartier.getEquipements()) {

            if (eq instanceof EspaceVertConnecte ev) {
                jardinsPane.getChildren().add(
                        buildEspaceVertCard(ev, majelPrincipal)
                );
            }
        }
    }

    private VBox buildMajelCard(MajelConnecte majel) {

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPrefWidth(380);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(
                majel.getNom() + " (" + majel.getId() + ")"
        );
        name.getStyleClass().add("card-title");

        Label badge = new Label(majel.getQualiteEau());

        badge.getStyleClass().add(
                "Arrosage_OK".equals(majel.getQualiteEau())
                        ? "badge-success"
                        : "badge-danger"
        );

        top.getChildren().addAll(name, badge);

        double pct = majel.verifierNiveauEau();

        ProgressBar jaugeEau = new ProgressBar(0);
        jaugeEau.setMaxWidth(Double.MAX_VALUE);
        jaugeEau.getStyleClass().add("water-progress");

        Timeline tl = new Timeline(
                new KeyFrame(
                        Duration.ZERO,
                        new KeyValue(jaugeEau.progressProperty(), 0)
                ),
                new KeyFrame(
                        Duration.millis(600),
                        new KeyValue(
                                jaugeEau.progressProperty(),
                                pct / 100.0
                        )
                )
        );

        tl.play();

        Label stats = new Label(
                String.format(
                        "Volume : %,.0f / %,.0f L (%.1f%%)\n" +
                                "Débit collecte : %.0f L/h • Économie : %.2f TND",
                        majel.getVolumeActuelLitres(),
                        majel.getCapaciteLitres(),
                        pct,
                        majel.getDebitCollectePluie(),
                        majel.calculerEconomie()
                )
        );

        stats.getStyleClass().add("card-body-text");

        Button btnAverse = new Button(
                "Simuler Averse (+2 500 L)"
        );
        btnAverse.getStyleClass().add("btn-cyan");

        btnAverse.setOnAction(e -> {

            majel.collecterEauPluie(2500.0);

            quartier.calculerEcoScore();

            afficherMessage(
                    "Averse simulée sur " +
                            majel.getNom() +
                            " : +2 500 L collectés."
            );

            refresh();

            if (onDataChanged != null) {
                onDataChanged.run();
            }
        });

        card.getChildren().addAll(
                top,
                jaugeEau,
                stats,
                btnAverse
        );

        return card;
    }

    private VBox buildEspaceVertCard(
            EspaceVertConnecte ev,
            MajelConnecte majelSource
    ) {

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPrefWidth(380);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(
                ev.getNom() + " (" + ev.getId() + ")"
        );
        name.getStyleClass().add("card-title");

        Label badge = new Label(
                ev.estEnModeEco()
                        ? "GOUTTE-À-GOUTTE ÉCO"
                        : "ARROSAGE STANDARD"
        );

        badge.getStyleClass().add(
                ev.estEnModeEco()
                        ? "badge-success"
                        : "badge-warning"
        );

        top.getChildren().addAll(name, badge);

        Label stats = new Label(
                String.format(
                        "Superficie : %.0f m² • Humidité sol : %.1f%%\n" +
                                "Réserve tampon : %.0f / %.0f L • Économie : %.2f TND/cycle",
                        ev.getSuperficieM2(),
                        ev.getHumiditeSolPct(),
                        ev.getVolumeActuelLitres(),
                        ev.getCapaciteLitres(),
                        ev.calculerEconomie()
                )
        );

        stats.getStyleClass().add("card-body-text");

        HBox actions = new HBox(10);

        Button btnArroser = new Button(
                "Déclencher Arrosage"
        );
        btnArroser.getStyleClass().add("btn-primary");

        MajelConnecte sourceInitiale =
                ev.getMajelSource() != null
                        ? ev.getMajelSource()
                        : majelSource;

        btnArroser.setDisable(
                arrosageSuspendu(sourceInitiale)
        );

        btnArroser.setOnAction(e -> {

            MajelConnecte source =
                    ev.getMajelSource() != null
                            ? ev.getMajelSource()
                            : majelSource;

            if (arrosageSuspendu(source)) {

                afficherMessage(
                        "Arrosage suspendu : sécheresse ou réserve hydrique inférieure à 30%."
                );

                return;
            }

            boolean ok = ev.declencherArrosage(source);

            if (ok) {

                quartier.calculerEcoScore();

                afficherMessage(
                        "Arrosage effectué sur " +
                                ev.getNom() +
                                " depuis " +
                                source.getNom() +
                                "."
                );

            } else {

                afficherMessage(
                        "Arrosage non déclenché (sol déjà humide >= 65% ou réserve Majel insuffisante)."
                );
            }

            refresh();

            if (onDataChanged != null) {
                onDataChanged.run();
            }
        });

        ToggleButton toggleEco = new ToggleButton(
                ev.estEnModeEco()
                        ? "Mode Éco : ON"
                        : "Mode Éco : OFF"
        );

        toggleEco.setSelected(ev.estEnModeEco());
        toggleEco.getStyleClass().add("btn-secondary");

        toggleEco.setOnAction(e -> {

            ev.basculerModeEco(toggleEco.isSelected());

            quartier.calculerEcoScore();

            refresh();

            if (onDataChanged != null) {
                onDataChanged.run();
            }
        });

        actions.getChildren().addAll(
                btnArroser,
                toggleEco
        );

        card.getChildren().addAll(
                top,
                stats,
                actions
        );

        return card;
    }

    private boolean arrosageSuspendu(MajelConnecte source) {

        boolean secheresseActive =
                !quartier.getAlertes().isEmpty()
                        && quartier.getAlertes()
                        .get(quartier.getAlertes().size() - 1)
                        .getTypeCrise() == TypeCrise.ALERTE_SECHERESSE;

        boolean reserveBasse =
                source == null || source.verifierNiveauEau() < 30.0;

        return secheresseActive || reserveBasse;
    }

    private void afficherMessage(String msg) {

        lblFeedback.setText(msg);
        lblFeedback.setVisible(true);
    }
}
