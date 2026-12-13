package com.ecopulse.service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EcoPulseDAO {

    // Exemple : enregistrer un citoyen dans la base
    public void ajouterCitoyen(String id, String nom, int ecoPoints) throws SQLException {
        String sql = "INSERT INTO citoyens (id, nom, eco_points) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE eco_points = VALUES(eco_points)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nom);
            ps.setInt(3, ecoPoints);
            ps.executeUpdate();
        }
    }

    // Exemple : enregistrer une alerte de crise dans la base
    public void enregistrerAlerte(String typeCrise, String message) throws SQLException {
        String sql = "INSERT INTO alertes_urbaines (type_crise, message) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, typeCrise);
            ps.setString(2, message);
            ps.executeUpdate();
        }
    }

    // Exemple : lire tous les citoyens sauvegardés
    public List<String> listerCitoyens() throws SQLException {
        List<String> liste = new ArrayList<>();
        String sql = "SELECT id, nom, eco_points FROM citoyens ORDER BY eco_points DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(rs.getString("id") + " - " + rs.getString("nom") + " (" + rs.getInt("eco_points") + " pts)");
            }
        }
        return liste;
    }
}