package com.edumanage.api.repository;

import com.edumanage.api.model.Alumno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {
    boolean existsByNumExpediente(String numExpediente);

    Optional<Alumno> findByUsuarioUsername(String username);
}
