package br.pucminas.matriculas.integration;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Implementação de demonstração: registra a notificação em log. Troque por uma chamada HTTP/fila real. */
@Component
public class LogCobrancaGateway implements CobrancaGateway {

    private static final Logger log = LoggerFactory.getLogger(LogCobrancaGateway.class);

    @Override
    public void notificarInscricao(String alunoId, String semestreId, List<String> disciplinaIds) {
        log.info("[COBRANCA] aluno={} semestre={} disciplinas={}", alunoId, semestreId, disciplinaIds);
    }
}
