package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record DisciplinaRequest(@NotBlank String codigo,
        @NotBlank String nome,
        @Min(value = 1, message = "informe ao menos 1 crédito") int creditos,
        @NotBlank String cursoId,
        @NotBlank String professorId,
        @NotBlank String semestreId) {}
