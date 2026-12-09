package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.*;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByAlunoIdAndSemestreIdAndTipoAndStatus(String alunoId, String semestreId, TipoMatricula tipo, StatusMatricula status);

    boolean existsByAlunoIdAndDisciplinaIdAndStatus(String alunoId, String disciplinaId, StatusMatricula status);

    List<Matricula> findByAlunoIdAndSemestreIdAndStatus(String alunoId, String semestreId, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    void deleteByAlunoId(String alunoId);
}
