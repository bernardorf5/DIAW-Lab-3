package br.pucminas.matriculas.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.stereotype.Service;

@Service
public class SemestreService {

    private final SemestreRepository semestres;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final CobrancaService cobranca;

    public SemestreService(SemestreRepository semestres, DisciplinaRepository disciplinas,
                           MatriculaRepository matriculas, CobrancaService cobranca) {
        this.semestres = semestres;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.cobranca = cobranca;
    }

    public List<SemestreResponse> listar() {
        return semestres.findAllByOrderByInicioMatriculasDesc().stream().map(SemestreResponse::de).toList();
    }

    public SemestreResponse atual() {
        return semestres.findFirstByEncerradoFalseOrderByInicioMatriculasDesc()
                .map(SemestreResponse::de)
                .orElseThrow(() -> ApiException.naoEncontrado("Nenhum semestre com matrículas em andamento"));
    }

    public SemestreResponse criar(SemestreRequest req) {
        if (!req.fimMatriculas().isAfter(req.inicioMatriculas())) {
            throw ApiException.invalido("O fim do período deve ser posterior ao início");
        }
        Semestre s = new Semestre();
        s.setRotulo(req.rotulo().trim());
        s.setInicioMatriculas(req.inicioMatriculas());
        s.setFimMatriculas(req.fimMatriculas());
        s.setEncerrado(false);
        return SemestreResponse.de(semestres.save(s));
    }

    public void remover(String id) {
        Semestre s = semestres.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Semestre não encontrado"));
        if (disciplinas.existsBySemestreId(id)) {
            throw ApiException.regra("O semestre possui disciplinas e não pode ser removido");
        }
        semestres.delete(s);
    }

    /**
     * Fecha o período de matrículas. Disciplinas com pelo menos 3 inscritos ficam ATIVAS;
     * as demais são CANCELADAS e suas matrículas também.
     */
    public SemestreResponse encerrar(String id) {
        Semestre s = semestres.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Semestre não encontrado"));
        if (s.isEncerrado()) {
            throw ApiException.regra("O período de matrículas já foi encerrado");
        }
        Set<String> alunosAfetados = new HashSet<>();
        for (Disciplina d : disciplinas.findBySemestreId(id)) {
            List<Matricula> ativas = matriculas.findByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
            if (ativas.size() >= Regras.MIN_ALUNOS_PARA_ATIVAR) {
                d.setStatus(StatusDisciplina.ATIVA);
            } else {
                d.setStatus(StatusDisciplina.CANCELADA);
                ativas.forEach(m -> m.setStatus(StatusMatricula.CANCELADA));
                matriculas.saveAll(ativas);
            }
            ativas.forEach(m -> alunosAfetados.add(m.getAlunoId()));
            disciplinas.save(d);
        }
        s.setEncerrado(true);
        semestres.save(s);
        alunosAfetados.forEach(alunoId -> cobranca.notificar(alunoId, id));
        return SemestreResponse.de(s);
    }
}
