package com.ecopulse.exceptions;

//Cette classe est une erreur personnalisée, elle est utilisée quand on cherche un équipement qui n'existe pas
//Elle utilise l'héritage, car elle hérite de la classe Exception

public class EquipementIntrouvableException extends Exception {
	
	// Constructeur : transmet le message d'erreur à la classe mère (super)
    public EquipementIntrouvableException(String message) {
        super(message);
    }
}