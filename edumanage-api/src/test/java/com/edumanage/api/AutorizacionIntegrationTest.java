package com.edumanage.api;

import com.edumanage.api.model.*;
import com.edumanage.api.repository.*;
import com.edumanage.api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AutorizacionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository usuarios;
    @Autowired AlumnoRepository alumnos;
    @Autowired ProfesorRepository profesores;
    @Autowired AsignaturaRepository asignaturas;
    @Autowired MatriculaRepository matriculas;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtService jwt;

    private Alumno alumnoA;
    private Profesor profesorA;
    private Asignatura asignaturaA;
    private Asignatura asignaturaB;
    private Matricula matriculaA;
    private String tokenAlumnoA;
    private String tokenAlumnoB;
    private String tokenProfesorA;
    private String tokenAdmin;

    @BeforeEach
    void prepararDatos() {
        matriculas.deleteAll(); asignaturas.deleteAll(); alumnos.deleteAll(); profesores.deleteAll(); usuarios.deleteAll();
        Usuario ua = usuario("alumnoA", Rol.ROLE_ESTUDIANTE);
        Usuario ub = usuario("alumnoB", Rol.ROLE_ESTUDIANTE);
        Usuario upa = usuario("profesorA", Rol.ROLE_PROFESOR);
        Usuario upb = usuario("profesorB", Rol.ROLE_PROFESOR);
        usuario("admin", Rol.ROLE_ADMIN);
        alumnoA = nuevoAlumno(ua, "EXP-001", "Ana");
        Alumno alumnoB = nuevoAlumno(ub, "EXP-002", "Luis");
        profesorA = nuevoProfesor(upa, "PRO-001", "Profe A");
        Profesor profesorB = nuevoProfesor(upb, "PRO-002", "Profe B");
        asignaturaA = nuevaAsignatura("Programación", profesorA);
        asignaturaB = nuevaAsignatura("Bases de datos", profesorB);
        matriculaA = new Matricula(); matriculaA.setAlumno(alumnoA); matriculaA.setAsignatura(asignaturaA); matriculas.save(matriculaA);
        Matricula otra = new Matricula(); otra.setAlumno(alumnoB); otra.setAsignatura(asignaturaB); matriculas.save(otra);
        tokenAlumnoA = jwt.generar("alumnoA"); tokenAlumnoB = jwt.generar("alumnoB");
        tokenProfesorA = jwt.generar("profesorA"); tokenAdmin = jwt.generar("admin");
    }

    @Test
    void alumnoSoloConsultaSusMatriculasYPerfil() throws Exception {
        mvc.perform(get("/api/matriculas").header("Authorization", bearer(tokenAlumnoA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].alumno.nombre").value("Ana"));
        mvc.perform(get("/api/alumnos/me").header("Authorization", bearer(tokenAlumnoA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana"));
        mvc.perform(get("/api/matriculas/" + matriculaA.getId()).header("Authorization", bearer(tokenAlumnoB)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/alumnos").header("Authorization", bearer(tokenAlumnoA))).andExpect(status().isForbidden());
        mvc.perform(post("/api/matriculas").header("Authorization", bearer(tokenAlumnoA)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"alumnoId\":1,\"asignaturaId\":1}")).andExpect(status().isForbidden());
    }

    @Test
    void profesorSoloConsultaSusAsignaturasYMatriculas() throws Exception {
        mvc.perform(get("/api/asignaturas").header("Authorization", bearer(tokenProfesorA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].nombre").value("Programación")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/matriculas").header("Authorization", bearer(tokenProfesorA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].alumno.nombre").value("Ana"));
        mvc.perform(get("/api/asignaturas/" + asignaturaB.getId()).header("Authorization", bearer(tokenProfesorA))).andExpect(status().isForbidden());
        mvc.perform(get("/api/profesores/me").header("Authorization", bearer(tokenProfesorA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Profe A"));
        mvc.perform(get("/api/alumnos/mis-companeros").header("Authorization", bearer(tokenProfesorA)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].nombre").value("Ana"));
    }

    @Test
    void administradorPuedeConsultarTodosLosRegistros() throws Exception {
        mvc.perform(get("/api/alumnos").header("Authorization", bearer(tokenAdmin))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/matriculas").header("Authorization", bearer(tokenAdmin))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void endpointsProtegidosRechazanUsuariosSinToken() throws Exception {
        mvc.perform(get("/api/matriculas")).andExpect(status().isForbidden());
    }

    @Test
    void loginDevuelveJwtParaCredencialesValidas() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"alumnoA\",\"password\":\"ClavePrueba123!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty()).andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    private Usuario usuario(String username, Rol rol) {
        Usuario u = new Usuario(); u.setUsername(username); u.setEmail(username + "@test.local");
        u.setPassword(encoder.encode("ClavePrueba123!")); u.setRoles(Set.of(rol)); return usuarios.save(u);
    }
    private Alumno nuevoAlumno(Usuario u, String expediente, String nombre) {
        Alumno a = new Alumno(); a.setUsuario(u); a.setNumExpediente(expediente); a.setNombre(nombre); a.setApellidos("Prueba"); return alumnos.save(a);
    }
    private Profesor nuevoProfesor(Usuario u, String numero, String nombre) {
        Profesor p = new Profesor(); p.setUsuario(u); p.setNumEmpleado(numero); p.setNombre(nombre); p.setApellidos("Prueba"); return profesores.save(p);
    }
    private Asignatura nuevaAsignatura(String nombre, Profesor profesor) {
        Asignatura a = new Asignatura(); a.setNombre(nombre); a.setDescripcion("Asignatura de prueba"); a.setHoras(6); a.setProfesor(profesor); return asignaturas.save(a);
    }
    private String bearer(String token) { return "Bearer " + token; }
}
