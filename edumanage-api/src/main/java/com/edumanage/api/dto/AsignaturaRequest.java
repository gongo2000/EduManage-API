package com.edumanage.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AsignaturaRequest(@NotBlank String nombre, String descripcion, @NotNull Integer horas, Long profesorId) {
}
