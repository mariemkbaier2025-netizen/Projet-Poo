package com.ecopulse.models;

import java.time.LocalDate;
/*
 * cette classe représente une réparation (maintenance) d'un équipement
 *  Elle garde l'identifiant, la date, le motif, le statut et l'équipement concerné
 *  cette classe utilise l'encapsulation, car ses attributs sont privés et on les lit ou les modifie avec des getters et des setters
 *   aussi l'association, car une intervention est liée à un EquipementUrbain
 */

public class InterventionMaintenance {
    private String idIntervention;
    private LocalDate datePlanifiee;
    private String motif;
    private String statut;
    
 // L'équipement a réparer
    public EquipementUrbain equipement;
    
//le constructeur crée une intervention avec ses informations de base
    public InterventionMaintenance(String idIntervention, LocalDate datePlanifiee, String motif, String statut) {
        this.idIntervention = idIntervention;
        this.datePlanifiee = datePlanifiee;
        this.motif = motif;
        this.statut = statut;
    }

 /* cette methode choisit l'équipement a réparer et met le statut à PLANIFIEE
  *  Si aucune date n'est donnée, elle met la date de demain
  */
    public void planifier(EquipementUrbain eq) {
        this.equipement = eq;
        this.statut = "PLANIFIEE";
        if (this.datePlanifiee == null) {
            this.datePlanifiee = LocalDate.now().plusDays(1);
        }
    }

    /*
     *  cette méthode termine la réparation. Le statut devient CLOTUREE
     *  l'équipement redevient actif
     */
    public void cloturerIntervention() {
        this.statut = "CLOTUREE";
        if (this.equipement != null) {
            this.equipement.setEtatSante(100.0);
            this.equipement.setActif(true);
        }
    }

   // Getters et Setters
    public String getIdIntervention() {
        return idIntervention;
    }

    public void setIdIntervention(String idIntervention) {
        this.idIntervention = idIntervention;
    }

    public LocalDate getDatePlanifiee() {
        return datePlanifiee;
    }

    public void setDatePlanifiee(LocalDate datePlanifiee) {
        this.datePlanifiee = datePlanifiee;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public EquipementUrbain getEquipement() {
        return equipement;
    }

    public void setEquipement(EquipementUrbain equipement) {
        this.equipement = equipement;
    }
}