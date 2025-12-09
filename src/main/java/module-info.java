
module com.example.student_formation {
        requires javafx.controls;
        requires javafx.fxml;
        requires java.sql;
        // ... autres requires ...

        opens com.example.student_formation to javafx.fxml;

        // --- AJOUTEZ CETTE LIGNE OBLIGATOIREMENT ---
        // Remplacez 'model' par le nom exact de votre package où se trouve Student.java
        opens com.example.student_formation.model to javafx.base;

        exports com.example.student_formation;
        }