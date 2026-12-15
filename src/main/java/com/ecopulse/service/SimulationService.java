package com.ecopulse.service;

import com.ecopulse.models.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service qui orchestre la simulation d'une crise climatique sur le quartier
 * et la maintenance prédictive. Il fait le lien entre l'interface
 * (SimulationView), le modèle (Quartier, équipements) et la base MySQL.
 */
public class SimulationService {

    /**
     * Résultat d'une simulation, transmis à l'interface.
     * Un record est une classe immuable : constructeur et accesseurs
     * (ex. nouveauEcoScore()) sont générés automatiquement.
     */
    public record ResultatSimulation(
            AlerteUrbaine alerte,           // l'alerte créée
            double nouveauEcoScore,         // EcoScore recalculé (0 à 100)
            double bilanElectriqueKw,       // production moins consommation
            double reserveHydriqueLitres,   // eau totale stockée
            double economieTotaleTnd,       // économies cumulées en dinars
            List<String> journalEtapes,     // journal horodaté de la simulation
            List<String> alertesCritiques   // messages affichés en rouge
    ) {}

    private final EcoPulseDAO ecoPulseDAO = new EcoPulseDAO(); // accès à MySQL
    private final Quartier quartier;                           // quartier simulé
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Le quartier est injecté par le constructeur
    public SimulationService(Quartier quartier) {
        this.quartier = quartier;
    }

    /**
     * Implémente le diagramme de séquence de simulation d'une crise climatique
     * et de maintenance prédictive, avec persistance MySQL.
     */
    public ResultatSimulation simulerCrise(TypeCrise typeCrise) {
        List<String> journal = new ArrayList<>();   // étapes affichées dans la console
        List<String> critiques = new ArrayList<>(); // alertes critiques à signaler

        journal.add(horodater("DÉMARRAGE SIMULATION — Scénario : " + typeCrise.name()));

        // Étape 1 : le quartier crée l'alerte (la gravité dépend du type de crise)
        AlerteUrbaine alerte = quartier.simulerAlerte(typeCrise);
        journal.add(horodater("Alerte créée [" + alerte.getIdAlerte() + "] — Gravité : " + alerte.getNiveauGravite() + "/5"));

        // Enregistrement de l'alerte dans MySQL
        String messageBd = String.format("[%s] Alerte %s sur %s — Gravité : %d/5",
                alerte.getIdAlerte(), typeCrise.name(), quartier.getNom(), alerte.getNiveauGravite());
        ecoPulseDAO.enregistrerAlerte(typeCrise.name(), messageBd);
        journal.add(horodater("BD MySQL : Alerte [" + alerte.getIdAlerte() + "] enregistrée avec succès"));

        // Gravité 4 ou 5 : on l'ajoute aux alertes critiques
        if (alerte.estCritique()) {
            critiques.add("ALERTE CRITIQUE (" + alerte.getNiveauGravite() + "/5) : " + typeCrise.name() + " sur " + quartier.getNom());
        }

        // Étape 2 : adaptation polymorphique des équipements et interface Pilotable
        double economieCumulee = 0.0;
        // Le mode éco n'est imposé que pour le pic électrique et la sécheresse
        boolean exigeModeEco = (typeCrise == TypeCrise.PIC_ELECTRIQUE_ETE_19H || typeCrise == TypeCrise.ALERTE_SECHERESSE);

        for (EquipementUrbain eq : quartier.getEquipements()) {
            // POLYMORPHISME : chaque classe réagit à sa manière à la même alerte
            eq.adapterSelonAlerte(alerte);
            double eco = eq.calculerEconomie();  // idem : calcul propre à chaque classe
            economieCumulee += eco;

            // Construction de la ligne de journal pour cet équipement
            StringBuilder logEq = new StringBuilder();
            logEq.append("Adaptation [").append(eq.getId()).append(" - ").append(eq.getNom()).append("] -> Économie : ")
                    .append(String.format("%.2f TND", eco));

            // Pattern matching : si l'équipement implémente Pilotable, on le caste en "pil"
            if (eq instanceof Pilotable pil && exigeModeEco) {
                pil.basculerModeEco(true);
                logEq.append(" | Interface Pilotable : Mode Éco ACTIVÉ");
            }
            journal.add(horodater(logEq.toString()));
        }

        // Étape 3 : maintenance prédictive (équipements avec etatSante < 50 %)
        for (EquipementUrbain eq : quartier.getEquipements()) {
            boolean besoinMaintenance = eq.verifierMaintenance();
            if (besoinMaintenance) {
                // On parcourt les interventions (stream) pour éviter les doublons
                boolean dejaPlanifiee = quartier.getInterventions().stream()
                        .anyMatch(i -> i.getEquipement() != null
                                && i.getEquipement().getId().equals(eq.getId())
                                && "PLANIFIEE".equalsIgnoreCase(i.getStatut()));

                if (!dejaPlanifiee) {
                    // Identifiant du type INT-2026-A3F, avec 3 caractères aléatoires
                    String idInt = "INT-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 3).toUpperCase();
                    String motif = String.format("etatSante = %.1f%% (< 50%%) détecté lors de %s", eq.getEtatSante(), typeCrise.name());
                    // Intervention prévue pour le lendemain, statut "PLANIFIEE"
                    InterventionMaintenance intervention = new InterventionMaintenance(
                            idInt, LocalDate.now().plusDays(1), motif, "PLANIFIEE"
                    );
                    intervention.planifier(eq);                 // rattachée à l'équipement
                    quartier.ajouterIntervention(intervention); // enregistrée dans le quartier
                    journal.add(horodater("MAINTENANCE PRÉDICTIVE : Intervention " + idInt + " PLANIFIÉE pour " + eq.getId()));
                } else {
                    journal.add(horodater("Maintenance déjà planifiée pour équipement dégradé : " + eq.getId() + " (" + String.format("%.1f%%", eq.getEtatSante()) + ")"));
                }
                // Dans les deux cas, l'équipement dégradé est signalé comme critique
                critiques.add("Équipement dégradé : " + eq.getNom() + " (" + String.format("%.1f%%", eq.getEtatSante()) + ") — Maintenance PLANIFIEE");
            }
        }

        // Étape 4 : recalcul des indicateurs du quartier et synthèse
        double nouveauScore = quartier.calculerEcoScore();
        double bilanKw = quartier.calculerBilanElectriqueKw();
        double reserveLitres = quartier.calculerReserveHydriqueLitres();

        journal.add(horodater(String.format("SYNTHÈSE QUARTIER — EcoScore : %.1f/100 | Bilan Électrique : %+.1f kW | Réserve Eau : %.0f L",
                nouveauScore, bilanKw, reserveLitres)));

        // Résultat envoyé à la vue (économie arrondie à 2 décimales)
        return new ResultatSimulation(
                alerte,
                nouveauScore,
                bilanKw,
                reserveLitres,
                Math.round(economieCumulee * 100.0) / 100.0,
                journal,
                critiques
        );
    }

    /**
     * Sauvegarde un citoyen et ses EcoPoints dans la base MySQL.
     */
    public void sauvegarderCitoyen(String idCitoyen, String nomCitoyen, int ecoPoints) {
        try {
            // Email généré à partir de l'identifiant (ex. cit-101@ecopulse.tn)
            String emailParDefaut = idCitoyen.toLowerCase() + "@ecopulse.tn";
            ecoPulseDAO.ajouterCitoyen(new Citoyen(idCitoyen, nomCitoyen, emailParDefaut, ecoPoints));
        } catch (SQLException e) {
            // Si MySQL est indisponible, l'application continue de fonctionner
            System.err.println("BD MySQL indisponible (citoyen) : " + e.getMessage());
        }
    }

    // Ajoute l'heure actuelle devant chaque message du journal
    private String horodater(String message) {
        return "[" + LocalTime.now().format(timeFormatter) + "] " + message;
    }
}