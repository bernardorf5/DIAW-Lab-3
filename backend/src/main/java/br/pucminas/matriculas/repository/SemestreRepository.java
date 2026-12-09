package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.*;

public interface SemestreRepository extends MongoRepository<Semestre, String> {
    Optional<Semestre> findFirstByEncerradoFalseOrderByInicioMatriculasDesc();

    List<Semestre> findAllByOrderByInicioMatriculasDesc();
}
