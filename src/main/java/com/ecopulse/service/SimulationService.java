package com.ecopulse.service;

import com.ecopulse.models.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SimulationService {

    public record ResultatSimulation(
            AlerteUrbaine alerte,
            double nouveauEcoScore,
            double bilanElectriqueKw,
            double reserveHydriqueLitres,
            double economieTotaleTnd,
            List<String> journalEtapes,
            List<String> alertesCritiques
    ) {}

    private final EcoPulseDAO ecoPulseDAO = new EcoPulseDAO();
    private final Quartier quartier;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    public SimulationService(Quartier quartier) {
        this.quartier = quartier;
    }

    /**
     * Implémente exactement le diagramme de séquence de simulation d'une crise climatique
     * et de maintenance prédictive, avec persistance MySQL.
     */
    public ResultatSimulation simulerCrise(TypeCrise typeCrise) {
        List<String> journal = new ArrayList<>();
        List<String> critiques = new ArrayList<>();

        journal.add(horodater("DÉMARRAGE SIMULATION — Scénario : " + typeCrise.name()));

        // Étape 1 : quartier.simulerAlerte(typeCrise) -> creerAlerte(typeCrise, niveauGravite)
        AlerteUrbaine alerte = quartier.simulerAlerte(typeCrise);
        journal.add(horodater("Alerte créée [" + alerte.getIdAlerte() + "] — Gravité : " + alerte.getNiveauGravite() + "/5"));

        // Persistance de l'alerte dans MySQL
        try {
            String messageBd = String.format("[%s] Alerte %s sur %s — Gravité : %d/5",
                    alerte.getIdAlerte(), typeCrise.name(), quartier.getNom(), alerte.getNiveauGravite());
            ecoPulseDAO.enregistrerAlerte(typeCrise.name(), messageBd);
            journal.add(horodater("BD MySQL : Alerte [" + alerte.getIdAlerte() + "] enregistrée avec succès"));
        } catch (SQLException e) {
            journal.add(horodater("BD MySQL indisponible (mode hors-ligne) : " + e.getMessage()));
        }

        if (alerte.estCritique()) {
            critiques.add("ALERTE CRITIQUE (" + alerte.getNiveauGravite() + "/5) : " + typeCrise.name() + " sur " + quartier.getNom());
        }

        // Étape 2 : Boucle 1 [pour chaque équipement] — Adaptation polymorphique & Pilotable
        double economieCumulee = 0.0;
        boolean exigeModeEco = (typeCrise == TypeCrise.PIC_ELECTRIQUE_ETE_19H || typeCrise == TypeCrise.ALERTE_SECHERESSE);

        for (EquipementUrbain eq : quartier.getEquipements()) {
            eq.adapterSelonAlerte(alerte);
            double eco = eq.calculerEconomie();
            economieCumulee += eco;

            StringBuilder logEq = new StringBuilder();
            logEq.append("Adaptation [").append(eq.getId()).append(" - ").append(eq.getNom()).append("] -> Économie : ")
                 .append(String.format("%.2f TND", eco));

            if (eq instanceof Pilotable pil && exigeModeEco) {
                pil.basculerModeEco(true);
                logEq.append(" | Interface Pilotable : Mode Éco ACTIVÉ");
            }
            journal.add(horodater(logEq.toString()));
        }

        // Étape 3 : Boucle 2 [pour chaque équipement] — Vérification maintenance prédictive
        for (EquipementUrbain eq : quartier.getEquipements()) {
            boolean besoinMaintenance = eq.verifierMaintenance();
            if (besoinMaintenance) {
                boolean dejaPlanifiee = quartier.getInterventions().stream()
                        .anyMatch(i -> i.getEquipement() != null
                                && i.getEquipement().getId().equals(eq.getId())
                                && "PLANIFIEE".equalsIgnoreCase(i.getStatut()));

                if (!dejaPlanifiee) {
                    String idInt = "INT-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 3).toUpperCase();
                    String motif = String.format("etatSante = %.1f%% (< 50%%) détecté lors de %s", eq.getEtatSante(), typeCrise.name());
                    InterventionMaintenance intervention = new InterventionMaintenance(
                            idInt, LocalDate.now().plusDays(1), motif, "PLANIFIEE"
                    );
                    intervention.planifier(eq);
                    quartier.getInterventions().add(intervention);
                    journal.add(horodater("MAINTENANCE PRÉDICTIVE : Intervention " + idInt + " PLANIFIÉE pour " + eq.getId()));
                } else {
                    journal.add(horodater("Maintenance déjà planifiée pour équipement dégradé : " + eq.getId() + " (" + String.format("%.1f%%", eq.getEtatSante()) + ")"));
                }
                critiques.add("Équipement dégradé : " + eq.getNom() + " (" + String.format("%.1f%%", eq.getEtatSante()) + ") — Maintenance PLANIFIEE");
            }
        }

        // Étape 4 : Recalcul de l'EcoScore et synthèse
        double nouveauScore = quartier.calculerEcoScore();
        double bilanKw = quartier.calculerBilanElectriqueKw();
        double reserveLitres = quartier.calculerReserveHydriqueLitres();

        journal.add(horodater(String.format("SYNTHÈSE QUARTIER — EcoScore : %.1f/100 | Bilan Électrique : %+.1f kW | Réserve Eau : %.0f L",
                nouveauScore, bilanKw, reserveLitres)));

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
     * Sauvegarde ou met à jour un citoyen et ses EcoPoints dans la base de données MySQL.
     */
    public void sauvegarderCitoyen(String idCitoyen, String nomCitoyen, int ecoPoints) {
        try {
            ecoPulseDAO.ajouterCitoyen(idCitoyen, nomCitoyen, ecoPoints);
        } catch (SQLException e) {
            System.err.println("BD MySQL indisponible (citoyen) : " + e.getMessage());
        }
    }

    private String horodater(String message) {
        return "[" + LocalTime.now().format(timeFormatter) + "] " + message;
    }
}