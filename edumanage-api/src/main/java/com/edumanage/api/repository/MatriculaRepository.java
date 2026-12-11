package com.edumanage.api.repository;

import com.edumanage.api.model.Alumno;
import com.edumanage.api.model.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    boolean existsByAlumnoIdAndAsignaturaId(Long alumnoId, Long asignaturaId);

    List<Matricula> findByAlumnoUsuarioUsername(String username);

    List<Matricula> findByAsignaturaProfesorUsuarioUsername(String username);

    @Query("select distinct m.alumno from Matricula m where m.asignatura.profesor.usuario.username = :username")
    List<Alumno> findDistinctAlumnosByProfesorUsername(@Param("username") String username);
}
