package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(@NotBlank String nome,
        @NotBlank String login,
        @NotBlank @Size(min = 6, message = "a senha deve ter no mínimo 6 caracteres") String senha,
        String cursoId,
        String registroAcademico,
        String departamento) {}
