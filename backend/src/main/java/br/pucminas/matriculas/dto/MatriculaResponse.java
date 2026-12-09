package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import java.time.LocalDateTime;

public record MatriculaResponse(String id, String disciplinaId, String codigo, String disciplinaNome,
        TipoMatricula tipo, StatusMatricula status, StatusDisciplina statusDisciplina, LocalDateTime criadaEm) {}
