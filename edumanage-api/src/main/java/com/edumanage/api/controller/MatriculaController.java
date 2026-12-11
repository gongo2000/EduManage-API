
package com.edumanage.api.controller;

import com.edumanage.api.model.Matricula;
import com.edumanage.api.repository.MatriculaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaRepository matriculaRepository;

    public MatriculaController(MatriculaRepository matriculaRepository) {
        this.matriculaRepository = matriculaRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESOR')")
    public ResponseEntity<List<Matricula>> listar() {
        return ResponseEntity.ok(matriculaRepository.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESOR')")
    public ResponseEntity<Matricula> obtener(@PathVariable Long id) {
        return matriculaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Matricula> crear(
            @RequestBody Matricula matricula) {

        Matricula nueva = matriculaRepository.save(matricula);

        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Matricula> actualizar(
            @PathVariable Long id,
            @RequestBody Matricula matricula) {

        return matriculaRepository.findById(id)
                .map(actual -> {

                    return ResponseEntity.ok(
                            matriculaRepository.save(matricula));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        if (!matriculaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        matriculaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
