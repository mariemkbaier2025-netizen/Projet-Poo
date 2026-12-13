package com.ecopulse.models;

public enum TypeCrise {
    JOURNEE_ENSOLEILLEE, // Fort soleil : production solaire maximale
    PIC_ELECTRIQUE_ETE_19H, // Pic de consommation (19h) : bornes en mode éco
    ALERTE_SECHERESSE, // Sécheresse : arrêt de l'arrosage des jardin
    PLUIE_AUTOMNE    // Pluie : remplissage des citernes (Majel)
}