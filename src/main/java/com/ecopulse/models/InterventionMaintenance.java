package com.ecopulse.models;

import java.time.LocalDate;

public class InterventionMaintenance {
    private String idIntervention;
    private LocalDate datePlanifiee;
    private String motif;
    private String statut;
    public EquipementUrbain equipement;

    public InterventionMaintenance(String idIntervention, LocalDate datePlanifiee, String motif, String statut) {
        this.idIntervention = idIntervention;
        this.datePlanifiee = datePlanifiee;
        this.motif = motif;
        this.statut = statut;
    }

    public void planifier(EquipementUrbain eq) {
        this.equipement = eq;
        this.statut = "PLANIFIEE";
        if (this.datePlanifiee == null) {
            this.datePlanifiee = LocalDate.now().plusDays(1);
        }
    }

    public void cloturerIntervention() {
        this.statut = "CLOTUREE";
        if (this.equipement != null) {
            this.equipement.setEtatSante(100.0);
            this.equipement.setActif(true);
        }
    }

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