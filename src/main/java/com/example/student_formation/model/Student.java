package com.example.student_formation.model;

public class Student {
    private String id;
    private String name;
    private float moyenne;
    private String formationId;

    public Student(String id, String name, float moyenne, String formationId) {
        // Validation immédiate lors de la création de l'objet
        if (moyenne < 0 || moyenne > 20) {
            throw new IllegalArgumentException("La moyenne doit être comprise entre 0 et 20.");
        }

        this.id = id;
        this.name = name;
        this.moyenne = moyenne;
        this.formationId = formationId;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public float getMoyenne() { return moyenne; }

    public void setMoyenne(float moyenne) {
        if (moyenne < 0 || moyenne > 20) {
            throw new IllegalArgumentException("La moyenne doit être comprise entre 0 et 20.");
        }
        this.moyenne = moyenne;
    }

    public String getFormationId() { return formationId; }
    public void setFormationId(String formationId) { this.formationId = formationId; }
}

