package com.example.student_formation.dao;

import com.example.student_formation.model.Formation;
import com.example.student_formation.util.BDConnection;

import java.sql.*;
        import java.util.ArrayList;
import java.util.List;

public class Formationdao implements CRUD<Formation, String> {

    @Override
    public void create(Formation obj) throws SQLException {
        Connection conn = BDConnection.getInstance().getConnection();
        String req = "INSERT INTO Formation (id, name) VALUES (?, ?)";

        // Note : Je ne mets pas de try-catch ici pour laisser l'exception remonter
        // vers le contrôleur (pour afficher l'alerte erreur).
        try (PreparedStatement pst = conn.prepareStatement(req)) {
            pst.setString(1, obj.getId());
            pst.setString(2, obj.getName());
            pst.executeUpdate();
        }
    }

    @Override
    public List<Formation> findAll() throws SQLException {
        List<Formation> list = new ArrayList<>();
        String req = "SELECT * FROM Formation";
        Connection conn = BDConnection.getInstance().getConnection();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(req)) {

            while (rs.next()) {
                Formation f = new Formation(
                        rs.getString("id"),
                        rs.getString("name")
                );
                list.add(f);
            }
        }
        return list;
    }

    // Méthodes update/delete/findById laissées vides ou simples si non demandées par le prof pour Formation
    @Override
    public Formation update(Formation obj) throws SQLException { return null; }

    @Override
    public Formation delete(String s) throws SQLException { return null; }

    @Override
    public Formation findById(String id) throws SQLException { return null; }
}
