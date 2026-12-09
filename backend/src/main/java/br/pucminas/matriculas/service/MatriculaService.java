package br.pucminas.matriculas.service;

import java.time.LocalDateTime;
import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.stereotype.Service;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final SemestreRepository semestres;
    private final UsuarioRepository usuarios;
    private final CobrancaService cobranca;

    public MatriculaService(MatriculaRepository matriculas, DisciplinaRepository disciplinas,
                            SemestreRepository semestres, UsuarioRepository usuarios, CobrancaService cobranca) {
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.semestres = semestres;
        this.usuarios = usuarios;
        this.cobranca = cobranca;
    }

    public List<MatriculaResponse> listarDoAluno(String alunoId, String semestreId) {
        return matriculas.findByAlunoIdAndSemestreIdAndStatus(alunoId, semestreId, StatusMatricula.ATIVA)
                .stream().map(this::toResponse).toList();
    }

    public MatriculaResponse matricular(String alunoId, MatriculaRequest req) {
        Disciplina d = disciplinas.findById(req.disciplinaId())
                .orElseThrow(() -> ApiException.naoEncontrado("Disciplina não encontrada"));
        exigirPeriodoAberto(d.getSemestreId());

        if (matriculas.existsByAlunoIdAndDisciplinaIdAndStatus(alunoId, d.getId(), StatusMatricula.ATIVA)) {
            throw ApiException.regra("Você já está matriculado nesta disciplina");
        }
        if (matriculas.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA) >= Regras.MAX_ALUNOS_POR_DISCIPLINA) {
            throw ApiException.regra("Disciplina lotada: as inscrições estão encerradas");
        }
        int limite = req.tipo() == TipoMatricula.OBRIGATORIA ? Regras.MAX_OBRIGATORIAS : Regras.MAX_OPTATIVAS;
        long jaInscritas = matriculas.countByAlunoIdAndSemestreIdAndTipoAndStatus(
                alunoId, d.getSemestreId(), req.tipo(), StatusMatricula.ATIVA);
        if (jaInscritas >= limite) {
            String nome = req.tipo() == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas";
            throw ApiException.regra("Limite de " + limite + " disciplinas " + nome + " atingido");
        }

        Matricula m = new Matricula();
        m.setAlunoId(alunoId);
        m.setDisciplinaId(d.getId());
        m.setSemestreId(d.getSemestreId());
        m.setTipo(req.tipo());
        m.setStatus(StatusMatricula.ATIVA);
        m.setCriadaEm(LocalDateTime.now());
        m = matriculas.save(m);
        cobranca.notificar(alunoId, d.getSemestreId());
        return toResponse(m);
    }

    public void cancelar(String alunoId, String matriculaId) {
        Matricula m = matriculas.findById(matriculaId)
                .orElseThrow(() -> ApiException.naoEncontrado("Matrícula não encontrada"));
        if (!m.getAlunoId().equals(alunoId)) {
            throw ApiException.proibido("Esta matrícula pertence a outro aluno");
        }
        if (m.getStatus() != StatusMatricula.ATIVA) {
            throw ApiException.regra("A matrícula já está cancelada");
        }
        exigirPeriodoAberto(m.getSemestreId());
        m.setStatus(StatusMatricula.CANCELADA);
        matriculas.save(m);
        cobranca.notificar(alunoId, m.getSemestreId());
    }

    public List<AlunoMatriculadoResponse> alunosDaDisciplina(String disciplinaId) {
        return matriculas.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA).stream()
                .map(m -> {
                    Usuario u = usuarios.findById(m.getAlunoId()).orElse(null);
                    String nome = u != null ? u.getNome() : "-";
                    String ra = u instanceof Aluno a ? a.getRegistroAcademico() : null;
                    return new AlunoMatriculadoResponse(m.getAlunoId(), nome, ra, m.getTipo(), m.getCriadaEm());
                })
                .toList();
    }

    private void exigirPeriodoAberto(String semestreId) {
        Semestre s = semestres.findById(semestreId)
                .orElseThrow(() -> ApiException.naoEncontrado("Semestre não encontrado"));
        if (!s.estaAberto(LocalDateTime.now())) {
            throw ApiException.regra("O período de matrículas não está aberto");
        }
    }

    private MatriculaResponse toResponse(Matricula m) {
        Disciplina d = disciplinas.findById(m.getDisciplinaId()).orElse(null);
        return new MatriculaResponse(m.getId(), m.getDisciplinaId(),
                d != null ? d.getCodigo() : "-", d != null ? d.getNome() : "-",
                m.getTipo(), m.getStatus(), d != null ? d.getStatus() : null, m.getCriadaEm());
    }
}
