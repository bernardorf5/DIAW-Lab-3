package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.*;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findBySemestreId(String semestreId);

    List<Disciplina> findByProfessorId(String professorId);

    boolean existsByCursoId(String cursoId);

    boolean existsByProfessorId(String professorId);

    boolean existsBySemestreId(String semestreId);
}
