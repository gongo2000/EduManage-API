package com.edumanage.api.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfesorRequest(@NotBlank String username, @NotBlank String email, @NotBlank String password,
                              @NotBlank String numEmpleado, @NotBlank String nombre, @NotBlank String apellidos,
                              String departamento) {
}
