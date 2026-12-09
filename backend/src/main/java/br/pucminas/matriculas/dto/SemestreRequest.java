package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record SemestreRequest(@NotBlank String rotulo, @NotNull LocalDateTime inicioMatriculas, @NotNull LocalDateTime fimMatriculas) {}
