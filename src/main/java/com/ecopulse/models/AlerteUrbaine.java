package com.ecopulse.models;

import java.time.LocalDateTime;
import java.util.List;

public class AlerteUrbaine {
    private String idAlerte;
    private TypeCrise typeCrise;
    private int niveauGravite;
    private LocalDateTime dateDeclenchement;

    public AlerteUrbaine(String idAlerte, TypeCrise typeCrise, int niveauGravite, LocalDateTime dateDeclenchement) {
        this.idAlerte = idAlerte;
        this.typeCrise = typeCrise;
        this.niveauGravite = Math.max(1, Math.min(5, niveauGravite));
        this.dateDeclenchement = dateDeclenchement != null ? dateDeclenchement : LocalDateTime.now();
    }

    public boolean estCritique() {
        return this.niveauGravite >= 4;
    }

    public void diffuserAuxEquipements(List<EquipementUrbain> eqs) {
        if (eqs == null) return;
        for (EquipementUrbain eq : eqs) {
            eq.adapterSelonAlerte(this);
        }
    }

    public String getIdAlerte() {
        return idAlerte;
    }

    public void setIdAlerte(String idAlerte) {
        this.idAlerte = idAlerte;
    }

    public TypeCrise getTypeCrise() {
        return typeCrise;
    }

    public void setTypeCrise(TypeCrise typeCrise) {
        this.typeCrise = typeCrise;
    }

    public int getNiveauGravite() {
        return niveauGravite;
    }

    public void setNiveauGravite(int niveauGravite) {
        this.niveauGravite = Math.max(1, Math.min(5, niveauGravite));
    }

    public LocalDateTime getDateDeclenchement() {
        return dateDeclenchement;
    }

    public void setDateDeclenchement(LocalDateTime dateDeclenchement) {
        this.dateDeclenchement = dateDeclenchement;
    }
}