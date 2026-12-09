package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.*;

public record UsuarioResponse(String id, String nome, String login, Perfil perfil, String cursoId, String registroAcademico, String departamento) {

    public static UsuarioResponse de(Usuario u) {
        String cursoId = null;
        String registro = null;
        String departamento = null;
        if (u instanceof Aluno a) {
            cursoId = a.getCursoId();
            registro = a.getRegistroAcademico();
        } else if (u instanceof Professor p) {
            departamento = p.getDepartamento();
        }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), cursoId, registro, departamento);
    }
}
