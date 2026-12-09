package br.pucminas.matriculas.service;

import java.util.List;

import br.pucminas.matriculas.integration.CobrancaGateway;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

/** Notifica o sistema de cobranças com as disciplinas vigentes do aluno no semestre. */
@Service
public class CobrancaService {

    private final MatriculaRepository matriculas;
    private final CobrancaGateway gateway;

    public CobrancaService(MatriculaRepository matriculas, CobrancaGateway gateway) {
        this.matriculas = matriculas;
        this.gateway = gateway;
    }

    public void notificar(String alunoId, String semestreId) {
        List<String> disciplinaIds = matriculas
                .findByAlunoIdAndSemestreIdAndStatus(alunoId, semestreId, StatusMatricula.ATIVA)
                .stream().map(Matricula::getDisciplinaId).toList();
        gateway.notificarInscricao(alunoId, semestreId, disciplinaIds);
    }
}
