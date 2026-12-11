package com.edumanage.api.repository;

import com.edumanage.api.model.Asignatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsignaturaRepository extends JpaRepository<Asignatura, Long> {
    List<Asignatura> findByProfesorUsuarioUsername(String username);
}
