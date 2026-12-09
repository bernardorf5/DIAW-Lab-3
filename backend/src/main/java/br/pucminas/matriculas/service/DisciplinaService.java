package br.pucminas.matriculas.service;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.stereotype.Service;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinas;
    private final CursoRepository cursos;
    private final UsuarioRepository usuarios;
    private final SemestreRepository semestres;
    private final MatriculaRepository matriculas;

    public DisciplinaService(DisciplinaRepository disciplinas, CursoRepository cursos, UsuarioRepository usuarios,
                             SemestreRepository semestres, MatriculaRepository matriculas) {
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.usuarios = usuarios;
        this.semestres = semestres;
        this.matriculas = matriculas;
    }

    public List<DisciplinaResponse> listarPorSemestre(String semestreId) {
        return disciplinas.findBySemestreId(semestreId).stream().map(this::toResponse).toList();
    }

    public List<DisciplinaResponse> listarDoProfessor(String professorId) {
        return disciplinas.findByProfessorId(professorId).stream().map(this::toResponse).toList();
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Disciplina não encontrada"));
    }

    public DisciplinaResponse criar(DisciplinaRequest req) {
        if (!cursos.existsById(req.cursoId())) {
            throw ApiException.invalido("Curso não encontrado");
        }
        boolean professorValido = usuarios.findById(req.professorId())
                .map(u -> u.getPerfil() == Perfil.PROFESSOR).orElse(false);
        if (!professorValido) {
            throw ApiException.invalido("Professor não encontrado");
        }
        Semestre s = semestres.findById(req.semestreId())
                .orElseThrow(() -> ApiException.invalido("Semestre não encontrado"));
        if (s.isEncerrado()) {
            throw ApiException.regra("Não é possível incluir disciplinas em um semestre encerrado");
        }
        Disciplina d = new Disciplina();
        d.setCodigo(req.codigo().trim());
        d.setNome(req.nome().trim());
        d.setCreditos(req.creditos());
        d.setCursoId(req.cursoId());
        d.setProfessorId(req.professorId());
        d.setSemestreId(req.semestreId());
        d.setStatus(StatusDisciplina.ABERTA);
        return toResponse(disciplinas.save(d));
    }

    public void remover(String id) {
        Disciplina d = buscar(id);
        if (matriculas.countByDisciplinaIdAndStatus(id, StatusMatricula.ATIVA) > 0) {
            throw ApiException.regra("A disciplina possui alunos matriculados e não pode ser removida");
        }
        disciplinas.delete(d);
    }

    public DisciplinaResponse toResponse(Disciplina d) {
        String cursoNome = cursos.findById(d.getCursoId()).map(Curso::getNome).orElse("-");
        String professorNome = usuarios.findById(d.getProfessorId()).map(Usuario::getNome).orElse("-");
        long inscritos = matriculas.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
        return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(),
                d.getCursoId(), cursoNome, d.getProfessorId(), professorNome,
                d.getSemestreId(), d.getStatus(),
                inscritos, Regras.MAX_ALUNOS_POR_DISCIPLINA, Regras.MIN_ALUNOS_PARA_ATIVAR,
                inscritos >= Regras.MAX_ALUNOS_POR_DISCIPLINA);
    }
}
