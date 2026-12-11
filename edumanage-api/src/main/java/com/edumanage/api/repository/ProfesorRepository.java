package com.edumanage.api.repository;

import com.edumanage.api.model.Profesor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {
    boolean existsByNumEmpleado(String numEmpleado);

    Optional<Profesor> findByUsuarioUsername(String username);
}
