package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Curso;

public record CursoResponse(String id, String nome, int creditos) {

    public static CursoResponse de(Curso c) {
        return new CursoResponse(c.getId(), c.getNome(), c.getCreditos());
    }
}
