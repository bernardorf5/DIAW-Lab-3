package br.pucminas.matriculas.controller;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.service.*;
import org.springframework.web.bind.annotation.*;

/** Consultas liberadas a qualquer usuário autenticado. */
@RestController
@RequestMapping("/api/semestres")
public class SemestreController {

    private final SemestreService semestres;
    private final DisciplinaService disciplinas;

    public SemestreController(SemestreService semestres, DisciplinaService disciplinas) {
        this.semestres = semestres;
        this.disciplinas = disciplinas;
    }

    @GetMapping("/atual")
    public SemestreResponse atual() {
        return semestres.atual();
    }

    @GetMapping("/{id}/disciplinas")
    public List<DisciplinaResponse> disciplinas(@PathVariable String id) {
        return disciplinas.listarPorSemestre(id);
    }
}
