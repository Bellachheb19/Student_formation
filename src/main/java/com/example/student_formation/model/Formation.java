package com.example.student_formation.model;

public class Formation {
    private String id;
    private String name;

    public Formation(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Important pour affichage dans la ComboBox JavaFX !
    @Override
    public String toString() {
        return this.name;
    }
}
