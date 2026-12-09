package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.TipoMatricula;
import java.time.LocalDateTime;

public record AlunoMatriculadoResponse(String alunoId, String nome, String registroAcademico, TipoMatricula tipo, LocalDateTime matriculadoEm) {}
