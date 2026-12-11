package com.edumanage.api.service;

import com.edumanage.api.dto.*;
import com.edumanage.api.model.*;
import com.edumanage.api.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@Transactional
public class AcademicoService {
    private final UsuarioRepository usuarios;
    private final AlumnoRepository alumnos;
    private final ProfesorRepository profesores;
    private final AsignaturaRepository asignaturas;
    private final MatriculaRepository matriculas;
    private final PasswordEncoder encoder;

    public AcademicoService(UsuarioRepository u, AlumnoRepository a, ProfesorRepository p, AsignaturaRepository as, MatriculaRepository m, PasswordEncoder e) {
        usuarios = u;
        alumnos = a;
        profesores = p;
        asignaturas = as;
        matriculas = m;
        encoder = e;
    }

    public Alumno crearAlumno(AlumnoRequest r) {
        comprobarUsuario(r.username(), r.email());
        if (alumnos.existsByNumExpediente(r.numExpediente()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El expediente ya existe");
        Usuario u = nuevoUsuario(r.username(), r.email(), r.password(), Rol.ROLE_ESTUDIANTE);
        Alumno a = new Alumno();
        a.setUsuario(usuarios.save(u));
        a.setNumExpediente(r.numExpediente());
        a.setNombre(r.nombre());
        a.setApellidos(r.apellidos());
        a.setCurso(r.curso());
        return alumnos.save(a);
    }

    public Profesor crearProfesor(ProfesorRequest r) {
        comprobarUsuario(r.username(), r.email());
        if (profesores.existsByNumEmpleado(r.numEmpleado()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El número de empleado ya existe");
        Usuario u = nuevoUsuario(r.username(), r.email(), r.password(), Rol.ROLE_PROFESOR);
        Profesor p = new Profesor();
        p.setUsuario(usuarios.save(u));
        p.setNumEmpleado(r.numEmpleado());
        p.setNombre(r.nombre());
        p.setApellidos(r.apellidos());
        p.setDepartamento(r.departamento());
        return profesores.save(p);
    }

    public Asignatura crearAsignatura(AsignaturaRequest r) {
        Asignatura a = new Asignatura();
        a.setNombre(r.nombre());
        a.setDescripcion(r.descripcion());
        a.setHoras(r.horas());
        if (r.profesorId() != null)
            a.setProfesor(profesores.findById(r.profesorId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesor no encontrado")));
        return asignaturas.save(a);
    }

    public Profesor buscarProfesor(Long id) {
        return profesores.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profesor no encontrado"));
    }

    public Matricula actualizarMatricula(Long id, MatriculaRequest r) {
        Matricula m = matriculas.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matrícula no encontrada"));
        m.setAlumno(alumnos.findById(r.alumnoId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alumno no encontrado")));
        m.setAsignatura(asignaturas.findById(r.asignaturaId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignatura no encontrada")));
        return matriculas.save(m);
    }

    public Matricula crearMatricula(MatriculaRequest r) {
        if (matriculas.existsByAlumnoIdAndAsignaturaId(r.alumnoId(), r.asignaturaId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El alumno ya está matriculado en esa asignatura");
        Matricula m = new Matricula();
        m.setAlumno(alumnos.findById(r.alumnoId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alumno no encontrado")));
        m.setAsignatura(asignaturas.findById(r.asignaturaId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignatura no encontrada")));
        return matriculas.save(m);
    }

    private void comprobarUsuario(String username, String email) {
        if (usuarios.existsByUsername(username))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de usuario ya existe");
        if (usuarios.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
    }

    private Usuario nuevoUsuario(String username, String email, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRoles(Set.of(rol));
        return u;
    }
}
