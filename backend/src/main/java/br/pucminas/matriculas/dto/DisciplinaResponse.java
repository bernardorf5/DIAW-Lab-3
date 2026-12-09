package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.StatusDisciplina;

public record DisciplinaResponse(String id, String codigo, String nome, int creditos,
        String cursoId, String cursoNome, String professorId, String professorNome,
        String semestreId, StatusDisciplina status,
        long inscritos, int vagasMax, int minimoParaAtivar, boolean lotada) {}
