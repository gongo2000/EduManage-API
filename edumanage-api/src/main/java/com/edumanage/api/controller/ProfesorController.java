
package com.edumanage.api.controller;

import com.edumanage.api.dto.ProfesorRequest;
import com.edumanage.api.model.Profesor;
import com.edumanage.api.repository.ProfesorRepository;
import com.edumanage.api.service.AcademicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/profesores")
public class ProfesorController {

    private final ProfesorRepository repository;
    private final AcademicoService service;

    public ProfesorController(ProfesorRepository repository,
                              AcademicoService service) {
        this.repository = repository;
        this.service = service;
    }

    // Obtener un profesor por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Profesor obtener(
            @PathVariable Long id,
            Authentication auth) {

        System.out.println("USUARIO: " + auth.getName());
        System.out.println("AUTORIDADES: " + auth.getAuthorities());

        Profesor profesor = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profesor no encontrado"
                ));

        System.out.println("PROFESOR ENCONTRADO: " + profesor.getNombre());

        return profesor;
    }

    // Listar todos los profesores
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Profesor> listar() {
        return repository.findAll();
    }

    // Obtener el perfil del profesor autenticado
    @GetMapping("/me")
    @PreAuthorize("hasRole('PROFESOR')")
    public Profesor miPerfil(Authentication auth) {

        return repository.findByUsuarioUsername(auth.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No existe un perfil de profesor para este usuario"
                        ));
    }

    // Crear un profesor
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Profesor crear(@Valid @RequestBody ProfesorRequest r) {
        return service.crearProfesor(r);
    }

    // Actualizar un profesor
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Profesor actualizar(@PathVariable Long id,
                               @RequestBody Profesor datos) {

        Profesor actual = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profesor no encontrado"
                ));

        actual.setNombre(datos.getNombre());
        actual.setApellidos(datos.getApellidos());
        actual.setNumEmpleado(datos.getNumEmpleado());
        actual.setDepartamento(datos.getDepartamento());

        return repository.save(actual);
    }

    // Eliminar un profesor
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {

        Profesor profesor = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Profesor no encontrado"
                ));

        repository.delete(profesor);
    }
}
