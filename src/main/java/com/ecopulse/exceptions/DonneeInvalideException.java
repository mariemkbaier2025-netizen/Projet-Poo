package com.ecopulse.exceptions;
/*
 * cette classe est une erreur personnalisée. Elle signale qu'une donnée saisie est fausse (ID vide, nom ou email incorrect, doublon)
 * Elle est utilisée  dans Quartier.ajouterEquipement() et Quartier.inscrireCitoyen()
 */

public class DonneeInvalideException extends Exception {
	
	// Constructeur qui reçoit un message décrivant l'erreur et Transmet le message à la classe Exception
    public DonneeInvalideException(String message) {
        super(message);
    }
}