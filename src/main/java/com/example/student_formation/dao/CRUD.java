package com.example.student_formation.dao;
import java.sql.SQLException;
import java.util.List;

public interface CRUD<T, ID> {
    void create(T obj) throws SQLException;
    List<T> findAll() throws SQLException; // J'utilise List au lieu de ResultSet pour JavaFX
    T update(T obj) throws SQLException;
    T delete(ID id) throws SQLException;
    T findById(ID id) throws SQLException;
}