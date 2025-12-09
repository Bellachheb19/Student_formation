package com.example.student_formation;


import com.example.student_formation.dao.Formationdao;
import com.example.student_formation.dao.Studentdao;
import com.example.student_formation.model.Formation;
import com.example.student_formation.model.Student;
import javafx.beans.property.SimpleFloatProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.List;

public class HelloController {

    // --- Éléments de l'interface (Liés via fx:id) ---
    @FXML private ComboBox<Formation> cbFormation;
    @FXML private Label lblMoyenneFormation;
    @FXML private Label lblMessage;

    @FXML private TableView<Student> tableStudents;
    @FXML private TableColumn<Student, String> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, Float> colMoyenne;
    @FXML private TableColumn<Student, Float> colMoyenneFormation;

    @FXML private TextField txtId;
    @FXML private TextField txtName;
    @FXML private TextField txtMoyenne;

    // --- DAO et Données ---
    private final Formationdao formationDao = new Formationdao();
    private final Studentdao studentDao = new Studentdao();
    private ObservableList<Student> studentsList = FXCollections.observableArrayList();

    // --- Initialisation ---
    @FXML
    public void initialize() {
        configureTable();
        loadFormations();

        // Ajout d'un écouteur : Quand on change la formation dans la ComboBox
        cbFormation.setOnAction(event -> loadStudentsForSelectedFormation());
    }

    private void configureTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colMoyenne.setCellValueFactory(new PropertyValueFactory<>("moyenne"));

        // Pour la colonne "Moyenne Formation", c'est une valeur calculée qui ne vient pas directement de l'objet Student
        // On ruse un peu pour l'afficher dans chaque ligne comme demandé
        colMoyenneFormation.setCellValueFactory(cellData -> {
            try {
                float moy = studentDao.getMoyenneFormation(cellData.getValue().getFormationId());
                return new SimpleFloatProperty(moy).asObject();
            } catch (SQLException e) {
                return new SimpleFloatProperty(0).asObject();
            }
        });

        tableStudents.setItems(studentsList);
    }

    private void loadFormations() {
        try {
            List<Formation> formations = formationDao.findAll();
            cbFormation.setItems(FXCollections.observableArrayList(formations));
        } catch (SQLException e) {
            showAlert("Erreur", "Impossible de charger les formations : " + e.getMessage());
        }
    }

    private void loadStudentsForSelectedFormation() {
        Formation selectedFormation = cbFormation.getSelectionModel().getSelectedItem();
        if (selectedFormation != null) {
            try {
                // 1. Charger la liste
                List<Student> students = studentDao.findByFormationId(selectedFormation.getId());
                studentsList.setAll(students);

                // 2. Mettre à jour le label de moyenne générale
                float moyGen = studentDao.getMoyenneFormation(selectedFormation.getId());
                lblMoyenneFormation.setText(String.format("%.2f", moyGen)); // Format 2 décimales

                // 3. Rafraichir la table pour mettre à jour la colonne "Moyenne Formation"
                tableStudents.refresh();

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // --- Action du Bouton "Ajouter" ---
    @FXML
    protected void onAjouterClick() {
        Formation selectedFormation = cbFormation.getSelectionModel().getSelectedItem();

        // 1. Vérification qu'une formation est choisie
        if (selectedFormation == null) {
            showAlert("Attention", "Veuillez sélectionner une formation d'abord !");
            return;
        }

        try {
            // 2. Récupération des données
            String id = txtId.getText();
            String name = txtName.getText();
            float moyenne = Float.parseFloat(txtMoyenne.getText());

            // 3. Validation de la moyenne (Logique métier)
            if (moyenne < 0 || moyenne > 20) {
                showAlert("Moyenne Invalide", "La moyenne doit être comprise entre 0 et 20.");
                return; // On arrête tout
            }

            // 4. Création et Ajout
            Student s = new Student(id, name, moyenne, selectedFormation.getId());
            studentDao.create(s);

            // 5. Mise à jour de l'affichage
            lblMessage.setText("Étudiant ajouté avec succès !");
            loadStudentsForSelectedFormation(); // Recharge la table pour voir le nouveau

            // Vider les champs
            txtId.clear();
            txtName.clear();
            txtMoyenne.clear();

        } catch (NumberFormatException e) {
            showAlert("Erreur de saisie", "La moyenne doit être un nombre (ex: 14.5).");
        } catch (IllegalArgumentException e) {
            // Capture l'exception levée par le constructeur de Student
            showAlert("Erreur", e.getMessage());
        } catch (SQLException e) {
            // Capture l'exception SQL (ex: ID dupliqué)
            showAlert("Erreur Base de Données", "Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    // Méthode utilitaire pour afficher des alertes jolies
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}