package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Perfil;

public record LoginResponse(String token, String id, String nome, Perfil perfil) {}
