package com.edumanage.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "profesores")
public class Profesor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;
    @Column(nullable = false, unique = true, length = 20)
    private String numEmpleado;
    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(nullable = false, length = 100)
    private String apellidos;
    private String departamento;

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario v) {
        usuario = v;
    }

    public String getNumEmpleado() {
        return numEmpleado;
    }

    public void setNumEmpleado(String v) {
        numEmpleado = v;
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

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String v) {
        departamento = v;
    }
}
