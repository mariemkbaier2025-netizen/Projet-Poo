package com.ecopulse.models;

import com.ecopulse.exceptions.CapaciteDepasseeException;
import com.ecopulse.exceptions.DonneeInvalideException;
import com.ecopulse.exceptions.EquipementIntrouvableException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class Quartier {
    private String idQuartier;
    private String nom;
    private double superficieHa;
    private double ecoScore;

    public List<EquipementUrbain> equipements;
    public List<Citoyen> citoyens;
    public List<AlerteUrbaine> alertes;
    public List<InterventionMaintenance> interventions;

    public Quartier(String idQuartier, String nom, double superficieHa, double ecoScore) {
        this.idQuartier = idQuartier;
        this.nom = nom;
        this.superficieHa = superficieHa;
        this.ecoScore = ecoScore;
        this.equipements = new ArrayList<>();
        this.citoyens = new ArrayList<>();
        this.alertes = new ArrayList<>();
        this.interventions = new ArrayList<>();
    }

    public void ajouterEquipement(EquipementUrbain eq) throws DonneeInvalideException, CapaciteDepasseeException {
        if (eq == null || eq.getId() == null || eq.getId().isBlank()) {
            throw new DonneeInvalideException("L'identifiant de l'équipement est invalide ou vide.");
        }
        if (equipements.size() >= 30) {
            throw new CapaciteDepasseeException("Capacité maximale du parc urbain atteinte (30 infrastructures).");
        }
        boolean existe = equipements.stream().anyMatch(e -> e.getId().equalsIgnoreCase(eq.getId()));
        if (existe) {
            throw new DonneeInvalideException("Un équipement avec l'ID '" + eq.getId() + "' existe déjà dans le quartier.");
        }
        this.equipements.add(eq);
        calculerEcoScore();
    }

    public boolean supprimerEquipement(String id) throws EquipementIntrouvableException {
        if (id == null || id.isBlank()) {
            throw new EquipementIntrouvableException("Identifiant d'équipement non fourni.");
        }
        boolean removed = this.equipements.removeIf(e -> e.getId().equalsIgnoreCase(id));
        if (!removed) {
            throw new EquipementIntrouvableException("Équipement introuvable avec l'identifiant : " + id);
        }
        calculerEcoScore();
        return true;
    }

    public double calculerBilanElectriqueKw() {
        double bilan = 0.0;
        for (EquipementUrbain eq : equipements) {
            if (eq instanceof EquipementEnergetique energetique) {
                bilan += energetique.calculerBilanEnergetique();
            }
        }
        return Math.round(bilan * 10.0) / 10.0;
    }

    public double calculerReserveHydriqueLitres() {
        double totalLitres = 0.0;
        for (EquipementUrbain eq : equipements) {
            if (eq instanceof MajelConnecte majel && majel.isActif()) {
                totalLitres += majel.getVolumeActuelLitres();
            }
        }
        return Math.round(totalLitres * 10.0) / 10.0;
    }

    public double calculerEcoScore() {
        if (equipements.isEmpty()) {
            this.ecoScore = 0.0;
            return 0.0;
        }
        double santeMoyenne = equipements.stream()
                .mapToDouble(EquipementUrbain::getEtatSante)
                .average()
                .orElse(70.0);

        double bilanKw = calculerBilanElectriqueKw();
        double bonusEnergie = bilanKw >= 0 ? Math.min(15.0, bilanKw * 0.4) : Math.max(-15.0, bilanKw * 0.3);

        double reserveLitres = calculerReserveHydriqueLitres();
        double bonusEau = Math.min(12.0, (reserveLitres / 50000.0) * 12.0);

        long nbPilotablesEco = equipements.stream()
                .filter(e -> e instanceof Pilotable p && p.estEnModeEco())
                .count();
        double bonusEcoMode = nbPilotablesEco * 3.0;

        double score = (santeMoyenne * 0.72) + bonusEnergie + bonusEau + bonusEcoMode;
        this.ecoScore = Math.max(0.0, Math.min(100.0, Math.round(score * 10.0) / 10.0));
        return this.ecoScore;
    }

    public AlerteUrbaine simulerAlerte(TypeCrise type) {
        int gravite = switch (type) {
            case PIC_ELECTRIQUE_ETE_19H -> 4;
            case ALERTE_SECHERESSE -> 5;
            case PLUIE_AUTOMNE -> 2;
            case JOURNEE_ENSOLEILLEE -> 1;
        };
        String idAlerte = "AL-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        AlerteUrbaine alerte = new AlerteUrbaine(idAlerte, type, gravite, LocalDateTime.now());
        this.alertes.add(alerte);
        return alerte;
    }

    public List<EquipementUrbain> listerEquipementsDegrades() {
        return equipements.stream()
                .filter(EquipementUrbain::verifierMaintenance)
                .collect(Collectors.toList());
    }

    public static Quartier initialiserDonneesCentreUrbainNord() {
        Quartier cun = new Quartier("Q-CUN-01", "Centre Urbain Nord - Tunis", 45.0, 84.5);

        OmbriereSolaire omb01 = new OmbriereSolaire(
                "OMB-01", "Ombrière Parking Nord", "Centre Urbain Nord", true, 92.0,
                60.0, 48.5, 300.0, 0.81, 650.0
        );

        BorneRecharge borne01 = new BorneRecharge(
                "BRN-01", "Borne Rapide Avenue", "Centre Urbain Nord", true, 42.0,
                50.0, 18.0, 4, 2, true
        );

        MajelConnecte majel01 = new MajelConnecte(
                "MAJ-01", "Majel Central Parc", "Centre Urbain Nord", true, 88.0,
                50000.0, 32000.0, "Arrosage_OK", 120.0
        );

        EspaceVertConnecte ev01 = new EspaceVertConnecte(
                "EV-01", "Jardin Public CUN", "Centre Urbain Nord", true, 95.0,
                2000.0, 450.0, 1200.0, 38.0, true
        );
        ev01.setMajelSource(majel01);

        OmbriereSolaire omb02 = new OmbriereSolaire(
                "OMB-02", "Ombrière Technopôle", "Centre Urbain Nord", true, 96.0,
                45.0, 36.2, 220.0, 0.84, 650.0
        );

        MajelConnecte majel02 = new MajelConnecte(
                "MAJ-02", "Majel Esplanade Facultés", "Centre Urbain Nord", true, 79.0,
                35000.0, 19500.0, "Arrosage_OK", 95.0
        );

        cun.equipements.add(omb01);
        cun.equipements.add(borne01);
        cun.equipements.add(majel01);
        cun.equipements.add(ev01);
        cun.equipements.add(omb02);
        cun.equipements.add(majel02);

        // Intervention planifiée initiale sur borne01 (maint01)
        InterventionMaintenance maint01 = new InterventionMaintenance(
                "INT-2026-08",
                LocalDate.of(2026, 7, 20),
                "etatSante = 42.0% (< 50%)",
                "PLANIFIEE"
        );
        maint01.planifier(borne01);
        cun.interventions.add(maint01);

        // Alerte initiale alerte19h
        AlerteUrbaine alerte19h = new AlerteUrbaine(
                "AL-2026-0719",
                TypeCrise.PIC_ELECTRIQUE_ETE_19H,
                4,
                LocalDateTime.of(2026, 7, 19, 19, 5)
        );
        cun.alertes.add(alerte19h);

        // Liste des citoyens vide au départ : alimentée uniquement par les connexions et MySQL
        cun.setEcoScore(84.5);
        return cun;
    }

    public String getIdQuartier() {
        return idQuartier;
    }

    public String getNom() {
        return nom;
    }

    public double getSuperficieHa() {
        return superficieHa;
    }

    public double getEcoScore() {
        return ecoScore;
    }

    public void setEcoScore(double ecoScore) {
        this.ecoScore = ecoScore;
    }

    public List<EquipementUrbain> getEquipements() {
        return equipements;
    }

    public List<Citoyen> getCitoyens() {
        return citoyens;
    }

    public List<AlerteUrbaine> getAlertes() {
        return alertes;
    }

    public List<InterventionMaintenance> getInterventions() {
        return interventions;
    }
}