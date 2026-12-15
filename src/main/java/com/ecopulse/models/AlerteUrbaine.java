package com.ecopulse.models;

import java.time.LocalDateTime;
import java.util.List;kk

/**
 * Représente une alerte urbaine déclenchée dans le quartier
 * (pic électrique, sécheresse, pluie, journée ensoleillée).
 * Elle est diffusée aux équipements, qui s'adaptent chacun à leur manière.
 */
public class AlerteUrbaine {

    // Attributs privés : encapsulation, accès uniquement via getters/setters
    private String idAlerte;              // identifiant unique, ex. "AL-2026-0719"
    private TypeCrise typeCrise;          // scénario climatique (énumération)
    private int niveauGravite;            // gravité de 1 (faible) à 5 (extrême)
    private LocalDateTime dateDeclenchement; // date et heure du déclenchement

    /**
     * Constructeur : initialise l'alerte en validant les données.
     */
    public AlerteUrbaine(String idAlerte, TypeCrise typeCrise, int niveauGravite, LocalDateTime dateDeclenchement) {
        this.idAlerte = idAlerte;
        this.typeCrise = typeCrise;
        // Math.min(5, ...) plafonne à 5, Math.max(1, ...) impose au moins 1
        // Exemple : 9 devient 5, et -2 devient 1
        this.niveauGravite = Math.max(1, Math.min(5, niveauGravite));
        // Si aucune date n'est fournie, on prend la date et l'heure actuelles
        this.dateDeclenchement = dateDeclenchement != null ? dateDeclenchement : LocalDateTime.now();
    }

    /**
     * Une alerte est critique à partir du niveau 4.
     * Utilisée par SimulationService pour remplir la liste des alertes critiques.
     */
    public boolean estCritique() {
        return this.niveauGravite >= 4;
    }

    /**
     * Envoie l'alerte à tous les équipements de la liste.
     * POLYMORPHISME : eq est vu comme un EquipementUrbain, mais Java exécute
     * la version de adapterSelonAlerte() propre à sa classe réelle
     * (OmbriereSolaire, BorneRecharge, MajelConnecte, EspaceVertConnecte).
     */
    public void diffuserAuxEquipements(List<EquipementUrbain> eqs) {
        if (eqs == null) return;      // protection contre une liste nulle
        for (EquipementUrbain eq : eqs) {
            eq.adapterSelonAlerte(this); // "this" : l'alerte courante est transmise
        }
    }

    // ----- Getters et setters -----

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

    // Même contrôle que dans le constructeur : la gravité reste toujours entre 1 et 5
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