package br.pucminas.matriculas.controller;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.service.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.Disciplina;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/professor/disciplinas")
public class ProfessorController {

    private final DisciplinaService disciplinas;
    private final MatriculaService matriculas;

    public ProfessorController(DisciplinaService disciplinas, MatriculaService matriculas) {
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
    }

    @GetMapping
    public List<DisciplinaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
        return disciplinas.listarDoProfessor(jwt.getSubject());
    }

    @GetMapping("/{id}/alunos")
    public List<AlunoMatriculadoResponse> alunos(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        Disciplina d = disciplinas.buscar(id);
        if (!d.getProfessorId().equals(jwt.getSubject())) {
            throw ApiException.proibido("Você não leciona esta disciplina");
        }
        return matriculas.alunosDaDisciplina(id);
    }
}
