package com.ecopulse.service;

import com.ecopulse.models.Citoyen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EcoPulseDAO {

    public void ajouterCitoyen(Citoyen citoyen) throws SQLException {
        String sql = "INSERT INTO citoyens (id_citoyen, nom_complet, email, solde_ecopoints) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, citoyen.getIdCitoyen());
            stmt.setString(2, citoyen.getNomComplet());
            stmt.setString(3, citoyen.getEmail());
            stmt.setInt(4, citoyen.getSoldeEcoPoints());
            stmt.executeUpdate();
        }
    }

    public void ajouterCitoyen(String idCitoyen, String nomComplet, int soldeEcoPoints) throws SQLException {
        String emailParDefaut = idCitoyen.toLowerCase() + "@ecopulse.tn";
        ajouterCitoyen(new Citoyen(idCitoyen, nomComplet, emailParDefaut, soldeEcoPoints));
    }

	public void enregistrerAlerte(String name, String messageBd) {
		// TODO Auto-generated method stub
		
	}
	public java.util.List<Citoyen> chargerCitoyens() throws SQLException {
        java.util.List<Citoyen> liste = new java.util.ArrayList<>();
        String sql = "SELECT id_citoyen, nom_complet, email, solde_ecopoints FROM citoyens";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Citoyen c = new Citoyen(
                        rs.getString("id_citoyen"),
                        rs.getString("nom_complet"),
                        rs.getString("email"),
                        rs.getInt("solde_ecopoints")
                );
                liste.add(c);
            }
        }
        return liste;
    }

    // Garde tes autres méthodes existantes en dessous (enregistrerAlerte, etc.)
}