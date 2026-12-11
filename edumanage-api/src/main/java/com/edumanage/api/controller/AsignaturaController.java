
package com.edumanage.api.controller;

import com.edumanage.api.model.Asignatura;
import com.edumanage.api.repository.AsignaturaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asignaturas")
public class AsignaturaController {

    private final AsignaturaRepository asignaturaRepository;

    public AsignaturaController(AsignaturaRepository asignaturaRepository) {
        this.asignaturaRepository = asignaturaRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESOR')")
    public ResponseEntity<List<Asignatura>> listar() {
        return ResponseEntity.ok(asignaturaRepository.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESOR')")
    public ResponseEntity<Asignatura> obtener(@PathVariable Long id) {
        return asignaturaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Asignatura> crear(
            @RequestBody Asignatura asignatura) {

        Asignatura nueva = asignaturaRepository.save(asignatura);

        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Asignatura> actualizar(
            @PathVariable Long id,
            @RequestBody Asignatura asignatura) {

        return asignaturaRepository.findById(id)
                .map(actual -> {
                    return ResponseEntity.ok(
                            asignaturaRepository.save(asignatura));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        if (!asignaturaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        asignaturaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
