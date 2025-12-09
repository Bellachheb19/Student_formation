package com.example.student_formation.dao;


import com.example.student_formation.model.Student;
import com.example.student_formation.util.BDConnection;

import java.sql.*;
        import java.util.ArrayList;
import java.util.List;

public class Studentdao implements CRUD<Student, String> {

    @Override
    public void create(Student student) throws SQLException {
        Connection conn = BDConnection.getInstance().getConnection();
        String req = "INSERT INTO Student (id, name, moyenne, formation_id) VALUES (?, ?, ?, ?)";

        // Si la base de données renvoie une erreur (ex: Check constraint moyenne < 0),
        // l'exception SQLException sera levée ici et capturée par le Contrôleur plus tard.
        try (PreparedStatement pst = conn.prepareStatement(req)) {
            pst.setString(1, student.getId());
            pst.setString(2, student.getName());
            pst.setFloat(3, student.getMoyenne());
            pst.setString(4, student.getFormationId());
            pst.executeUpdate();
            System.out.println("Etudiant ajouté avec succès");
        }
    }

    @Override
    public Student update(Student student) throws SQLException {
        Connection conn = BDConnection.getInstance().getConnection();
        String req = "UPDATE Student SET name = ?, moyenne = ?, formation_id = ? WHERE id = ?";

        try (PreparedStatement pst = conn.prepareStatement(req)) {
            pst.setString(1, student.getName());
            pst.setFloat(2, student.getMoyenne());
            pst.setString(3, student.getFormationId());
            pst.setString(4, student.getId());

            int rows = pst.executeUpdate();
            if (rows > 0) {
                System.out.println("Mise à jour réussie");
                return student;
            }
        }
        return null;
    }

    @Override
    public Student delete(String id) throws SQLException {
        Connection conn = BDConnection.getInstance().getConnection();
        String req = "DELETE FROM Student WHERE id = ?";

        try (PreparedStatement pst = conn.prepareStatement(req)) {
            pst.setString(1, id);
            pst.executeUpdate();
        }
        return null; // On pourrait retourner l'objet supprimé si besoin
    }

    @Override
    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String req = "SELECT * FROM Student";
        Connection conn = BDConnection.getInstance().getConnection();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(req)) {
            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
        }
        return list;
    }

    // --- METHODES SPECIFIQUES (Hors CRUD standard) ---

    // 1. Trouver les étudiants d'une formation spécifique
    public List<Student> findByFormationId(String formationId) throws SQLException {
        List<Student> list = new ArrayList<>();
        String req = "SELECT * FROM Student WHERE formation_id = ?";
        Connection conn = BDConnection.getInstance().getConnection();

        try (PreparedStatement pst = conn.prepareStatement(req)) {
            pst.setString(1, formationId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToStudent(rs));
                }
            }
        }
        return list;
    }

    // 2. Calculer la moyenne de la formation
    public float getMoyenneFormation(String formationId) throws SQLException {
        String req = "SELECT AVG(moyenne) as moy_gen FROM Student WHERE formation_id = ?";
        Connection conn = BDConnection.getInstance().getConnection();
        float moy = 0;

        try (PreparedStatement pst = conn.prepareStatement(req)) {
            pst.setString(1, formationId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    moy = rs.getFloat("moy_gen");
                }
            }
        }
        return moy;
    }

    // Méthode utilitaire pour éviter de répéter le code
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("id"),
                rs.getString("name"),
                rs.getFloat("moyenne"),
                rs.getString("formation_id")
        );
    }

    @Override
    public Student findById(String id) throws SQLException {
        // Non implémenté pour l'instant car non requis explicitement
        return null;
    }
}