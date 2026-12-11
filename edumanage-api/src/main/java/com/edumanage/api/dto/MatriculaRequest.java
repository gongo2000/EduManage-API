package com.edumanage.api.dto;

import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(@NotNull Long alumnoId, @NotNull Long asignaturaId) {
}
