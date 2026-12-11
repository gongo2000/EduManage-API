package com.edumanage.api.dto;
import jakarta.validation.constraints.NotBlank;
public record AlumnoRequest(@NotBlank String username, @NotBlank String email, @NotBlank String password,
                            @NotBlank String numExpediente, @NotBlank String nombre, @NotBlank String apellidos,
                            String curso) {
}
