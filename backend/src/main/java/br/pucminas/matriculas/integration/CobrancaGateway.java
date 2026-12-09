package br.pucminas.matriculas.integration;

import java.util.List;

/** Porta de saída para o sistema de cobranças (externo ao sistema de matrículas). */
public interface CobrancaGateway {

    void notificarInscricao(String alunoId, String semestreId, List<String> disciplinaIds);
}
