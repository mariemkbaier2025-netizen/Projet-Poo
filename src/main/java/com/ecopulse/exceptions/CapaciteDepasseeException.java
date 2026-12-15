package com.ecopulse.exceptions;
/*
 * Cette classe représente une exception personnalisée.  Elle signale que le parc urbain est plein
 * Elle est utilisée dans Quartier.ajouterEquipement() et elle est attrapée dans MaintenanceView
 */

public class CapaciteDepasseeException extends Exception {
	
	// Constructeur : transmet le message d'erreur à la classe mère (super)
    public CapaciteDepasseeException(String message) {
           super(message);
    }
}