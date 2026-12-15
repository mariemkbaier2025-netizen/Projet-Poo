package com.ecopulse.models;

import com.ecopulse.exceptions.CapaciteDepasseeException;
import com.ecopulse.exceptions.DonneeInvalideException;
import com.ecopulse.exceptions.EquipementIntrouvableException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/*
 * cette classe représente un quartier de la ville (ici le Centre Urbain Nord)
 * Elle gère ses équipements, ses citoyens, ses alertes et ses interventions et elle calcule les bilans (électricité, eau) et l'EcoScore.
 */

public class Quartier {
    private final String idQuartier;
    private final String nom;
    private final double superficieHa;
    private double ecoScore;

    
// Les listes sont privées
    private final List<EquipementUrbain> equipements;
    private final List<Citoyen> citoyens;
    private final List<AlerteUrbaine> alertes;
    private final List<InterventionMaintenance> interventions;

 //le constructeur crée un quartier et prépare les 4 listes vides   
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
/*
 * Rôle : cette méthode ajoute un équipement au quartier après trois vérifications :ID valide, capacité inférieure à 30, ID pas déjà utilisé.
 *  Sinon, elle lance une exception
 * Ensuite elle recalcule l'EcoScore.
 */
    
    public void ajouterEquipement(EquipementUrbain eq) throws DonneeInvalideException, CapaciteDepasseeException {
        if (eq == null || eq.getId() == null || eq.getId().isBlank()) {
            throw new DonneeInvalideException("L'identifiant de l'équipement est invalide ou vide.");
        }
        if (equipements.size() >= 30) {
            throw new CapaciteDepasseeException("Capacité maximale du parc urbain atteinte (30 infrastructures).");
        }
        boolean existe = equipements.stream().anyMatch(e -> e.getId().equalsIgnoreCase(eq.getId()));
        if (existe) {
            throw new DonneeInvalideException("Un équipement avec l'ID '" + eq.getId() + "' existe déja  dans le quartier.");
        }
        this.equipements.add(eq);
        calculerEcoScore();
    }
    
/*
 * cette méthode supprime un équipement grâce à son ID
 * Si l'équipement n'existe pas, elle lance EquipementIntrouvableException
 */
    public boolean supprimerEquipement(String id) throws EquipementIntrouvableException {
        if (id == null || id.isBlank()) {
            throw new EquipementIntrouvableException("Identifiant d'équipement non fourni.");
        }
        boolean removed = this.equipements.removeIf(e -> e.getId().equalsIgnoreCase(id));
        if (!removed) {
            throw new EquipementIntrouvableException("équipement introuvable avec l'identifiant : " + id);
        }
        calculerEcoScore();
        return true;
    }

   //la méthode inscrireCitoyen vérifie le nom et l'email, puis crée et enregistre un citoyen
    
    public Citoyen inscrireCitoyen(String nomComplet, String email) throws DonneeInvalideException {
        String nomNettoye = (nomComplet == null) ? "" : nomComplet.trim();
        String emailNettoye = (email == null) ? "" : email.trim().toLowerCase();

        if (nomNettoye.length() < 3 || !nomNettoye.matches("^[\\p{L}][\\p{L} '-]{1,58}[\\p{L}]$")) {
            throw new DonneeInvalideException("Nom invalide (minimum 3 lettres, sans chiffres).");
        }
        if (emailNettoye.isEmpty() || !emailNettoye.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new DonneeInvalideException("Adresse email invalide (ex: nom@domaine.tn).");
        }
        if (rechercherCitoyenParEmail(emailNettoye).isPresent()) {
            throw new DonneeInvalideException("Cet email est déja  enregistré dans le quartier.");
        }

        String idGenere = genererIdCitoyenUnique();
        Citoyen nouveau = new Citoyen(idGenere, nomNettoye, emailNettoye, 0);
        this.citoyens.add(nouveau);
        return nouveau;
    }

//cette méthode cherche un citoyen avec son email
// Optional veut dire que le résultat peut être vide
    public Optional<Citoyen> rechercherCitoyenParEmail(String email) {
        if (email == null) return Optional.empty();
        return citoyens.stream()
                .filter(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email.trim()))
                .findFirst();
    }

 //cette méthode fabrique un nouvel ID de citoyen   
    private String genererIdCitoyenUnique() {
        int maxNum = 100;
        for (Citoyen c : citoyens) {
            String id = c.getIdCitoyen();
            if (id != null && id.startsWith("CIT-")) {
                try {
                    int num = Integer.parseInt(id.substring(4));
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        String candidat;
        do {
            maxNum++;
            candidat = "CIT-" + maxNum;
        } while (idCitoyenExiste(candidat));
        return candidat;
    }
//cette méthode vérifie si un ID de citoyen existe déja
    private boolean idCitoyenExiste(String idRecherche) {
        return citoyens.stream().anyMatch(c -> idRecherche.equalsIgnoreCase(c.getIdCitoyen()));
    }

//cette méthode ajoute une intervention de maintenance a la liste    
    public void ajouterIntervention(InterventionMaintenance intervention) {
        if (intervention != null) {
            this.interventions.add(intervention);
        }
    }

//cette méthode additionne le bilan énergetique de tous les équipements énergetiques    
    public double calculerBilanElectriqueKw() {
        double bilan = 0.0;
        for (EquipementUrbain eq : equipements) {
            if (eq instanceof EquipementEnergetique energetique) {
                bilan += energetique.calculerBilanEnergetique();
            }
        }
        return Math.round(bilan * 10.0) / 10.0;
    }

//cette méthode additionne l'eau stocké dans les équipements de stockage hydrique actifs
    public double calculerReserveHydriqueLitres() {
        double totalLitres = 0.0;
        for (EquipementUrbain eq : equipements) {
            if (eq instanceof StockageHydrique stockage && stockage.isActif()) {
                totalLitres += stockage.getVolumeActuelLitres();
            }
        }
        return Math.round(totalLitres * 10.0) / 10.0;
    }

//cette méthode calcule la note écologique du quartier (de 0 à 100)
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

//cette méthode crée une alerte de test selon le type de crise    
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

//cette méthode donne la liste des équipements qui ont besoin de maintenance    
    public List<EquipementUrbain> listerEquipementsDegrades() {
        return equipements.stream()
                .filter(EquipementUrbain::verifierMaintenance)
                .collect(Collectors.toList());
    }

    public static Quartier initialiserDonneesCentreUrbainNord() {
        Quartier cun = new Quartier("Q-CUN-01", "Centre Urbain Nord - Tunis", 45.0, 84.5);

        OmbriereSolaire omb01 = new OmbriereSolaire(
                "OMB-01", "Ombriére Parking Nord", "Centre Urbain Nord", true, 92.0,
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
                "OMB-02", "Ombriére Technopole", "Centre Urbain Nord", true, 96.0,
                45.0, 36.2, 220.0, 0.84, 650.0
        );
        MajelConnecte majel02 = new MajelConnecte(
                "MAJ-02", "Majel Esplanade Facultés", "Centre Urbain Nord", true, 79.0,
                35000.0, 19500.0, "Arrosage_OK", 95.0
        );

        try {
            cun.ajouterEquipement(omb01);
            cun.ajouterEquipement(borne01);
            cun.ajouterEquipement(majel01);
            cun.ajouterEquipement(ev01);
            cun.ajouterEquipement(omb02);
            cun.ajouterEquipement(majel02);
        } catch (DonneeInvalideException | CapaciteDepasseeException ignored) {
        }

        InterventionMaintenance maint01 = new InterventionMaintenance(
                "INT-2026-08",
                LocalDate.of(2026, 7, 20),
                "etatSante = 42.0% (< 50%)",
                "PLANIFIEE"
        );
        maint01.planifier(borne01);
        cun.ajouterIntervention(maint01);

        AlerteUrbaine alerte19h = new AlerteUrbaine(
                "AL-2026-0719",
                TypeCrise.PIC_ELECTRIQUE_ETE_19H,
                4,
                LocalDateTime.of(2026, 7, 19, 19, 5)
        );
        cun.alertes.add(alerte19h);

        cun.setEcoScore(84.5);
        return cun;
    }

//Getters et Setters    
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
        return Collections.unmodifiableList(equipements);
    }

    public List<Citoyen> getCitoyens() {
        return Collections.unmodifiableList(citoyens);
    }

    public List<AlerteUrbaine> getAlertes() {
        return Collections.unmodifiableList(alertes);
    }

    public List<InterventionMaintenance> getInterventions() {
        return Collections.unmodifiableList(interventions);
    }
}