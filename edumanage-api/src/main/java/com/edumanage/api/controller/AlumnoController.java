
package com.edumanage.api.controller;

import com.edumanage.api.model.Alumno;
import com.edumanage.api.repository.AlumnoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alumnos")
public class AlumnoController {

    private final AlumnoRepository alumnoRepository;

    public AlumnoController(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESOR')")
    public ResponseEntity<List<Alumno>> listar() {
        return ResponseEntity.ok(alumnoRepository.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESOR')")
    public ResponseEntity<Alumno> obtener(@PathVariable Long id) {
        return alumnoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Alumno> crear(@RequestBody Alumno alumno) {
        Alumno nuevo = alumnoRepository.save(alumno);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Alumno> actualizar(
            @PathVariable Long id,
            @RequestBody Alumno alumno) {

        return alumnoRepository.findById(id)
                .map(actual -> {
                    actual.setUsuario(alumno.getUsuario());
                    actual.setNumExpediente(alumno.getNumExpediente());
                    actual.setNombre(alumno.getNombre());
                    actual.setApellidos(alumno.getApellidos());
                    actual.setCurso(alumno.getCurso());

                    return ResponseEntity.ok(
                            alumnoRepository.save(actual));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        if (!alumnoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        alumnoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
