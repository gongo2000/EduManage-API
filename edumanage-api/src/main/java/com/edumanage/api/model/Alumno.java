package com.edumanage.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "alumnos")
public class Alumno {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;
    @Column(nullable = false, unique = true, length = 20)
    private String numExpediente;
    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(nullable = false, length = 100)
    private String apellidos;
    private String curso;

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario v) {
        usuario = v;
    }

    public String getNumExpediente() {
        return numExpediente;
    }

    public void setNumExpediente(String v) {
        numExpediente = v;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        nombre = v;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String v) {
        apellidos = v;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String v) {
        curso = v;
    }
}
