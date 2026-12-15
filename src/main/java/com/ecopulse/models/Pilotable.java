package com.ecopulse.models;


 // Interface définissant la capacité de bridage en mode économique.
 
public interface Pilotable {

    // Active ou désactive le mode économique
    void basculerModeEco(boolean actif);

    // Retourne l'état du mode économique
    boolean estEnModeEco();
}