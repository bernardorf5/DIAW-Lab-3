package br.pucminas.matriculas.service;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.stereotype.Service;

@Service
public class CursoService {

    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;

    public CursoService(CursoRepository cursos, DisciplinaRepository disciplinas) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
    }

    public List<CursoResponse> listar() {
        return cursos.findAll().stream().map(CursoResponse::de).toList();
    }

    public CursoResponse criar(CursoRequest req) {
        Curso c = new Curso();
        c.setNome(req.nome().trim());
        c.setCreditos(req.creditos());
        return CursoResponse.de(cursos.save(c));
    }

    public void remover(String id) {
        Curso c = cursos.findById(id).orElseThrow(() -> ApiException.naoEncontrado("Curso não encontrado"));
        if (disciplinas.existsByCursoId(id)) {
            throw ApiException.regra("O curso possui disciplinas e não pode ser removido");
        }
        cursos.delete(c);
    }
}
