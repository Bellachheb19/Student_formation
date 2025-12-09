package com.example.student_formation.util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class BDConnection {
        private static BDConnection instance;
        private Connection connection;

        // Vos identifiants Oracle
        private static final String URL = "jdbc:oracle:thin:@127.0.0.1:1521/ORCL";
        private static final String USER = "C##OPTIM25";
        private static final String PASSWORD = "optim25pw";

        private BDConnection() throws SQLException {
            try {
                // Chargement du driver Oracle
                Class.forName("oracle.jdbc.driver.OracleDriver");
                this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connected to database Oracle.");
            } catch (ClassNotFoundException e) {
                System.out.println("Driver Oracle introuvable !");
                e.printStackTrace();
            } catch (SQLException e) {
                System.out.println("Erreur lors de la connexion à la DB");
                throw e;
            }
        }

        public static BDConnection getInstance() throws SQLException {
            if (instance == null) {
                instance = new BDConnection();
            } else if (instance.getConnection().isClosed()) {
                // Sécurité : si la connexion a été fermée par erreur, on la relance
                instance = new BDConnection();
            }
            return instance;
        }

        public Connection getConnection() {
            return connection;
        }
}
