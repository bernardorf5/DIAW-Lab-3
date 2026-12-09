package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CursoRequest(@NotBlank String nome, @Min(value = 1, message = "informe ao menos 1 crédito") int creditos) {}
