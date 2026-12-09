package br.pucminas.matriculas.controller;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final CursoService cursos;
    private final UsuarioService usuarios;
    private final SemestreService semestres;
    private final DisciplinaService disciplinas;
    private final MatriculaService matriculas;

    public SecretariaController(CursoService cursos, UsuarioService usuarios, SemestreService semestres,
                                DisciplinaService disciplinas, MatriculaService matriculas) {
        this.cursos = cursos;
        this.usuarios = usuarios;
        this.semestres = semestres;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
    }

    // ---- cursos
    @GetMapping("/cursos")
    public List<CursoResponse> listarCursos() { return cursos.listar(); }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public CursoResponse criarCurso(@Valid @RequestBody CursoRequest req) { return cursos.criar(req); }

    @DeleteMapping("/cursos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerCurso(@PathVariable String id) { cursos.remover(id); }

    // ---- alunos
    @GetMapping("/alunos")
    public List<UsuarioResponse> listarAlunos() { return usuarios.listar(Perfil.ALUNO); }

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criarAluno(@Valid @RequestBody UsuarioRequest req) { return usuarios.criar(Perfil.ALUNO, req); }

    @DeleteMapping("/alunos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerAluno(@PathVariable String id) { usuarios.remover(Perfil.ALUNO, id); }

    // ---- professores
    @GetMapping("/professores")
    public List<UsuarioResponse> listarProfessores() { return usuarios.listar(Perfil.PROFESSOR); }

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criarProfessor(@Valid @RequestBody UsuarioRequest req) { return usuarios.criar(Perfil.PROFESSOR, req); }

    @DeleteMapping("/professores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerProfessor(@PathVariable String id) { usuarios.remover(Perfil.PROFESSOR, id); }

    // ---- semestres (currículo e período de matrículas)
    @GetMapping("/semestres")
    public List<SemestreResponse> listarSemestres() { return semestres.listar(); }

    @PostMapping("/semestres")
    @ResponseStatus(HttpStatus.CREATED)
    public SemestreResponse criarSemestre(@Valid @RequestBody SemestreRequest req) { return semestres.criar(req); }

    @PostMapping("/semestres/{id}/encerrar")
    public SemestreResponse encerrarSemestre(@PathVariable String id) { return semestres.encerrar(id); }

    @DeleteMapping("/semestres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerSemestre(@PathVariable String id) { semestres.remover(id); }

    // ---- disciplinas
    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaResponse criarDisciplina(@Valid @RequestBody DisciplinaRequest req) { return disciplinas.criar(req); }

    @DeleteMapping("/disciplinas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerDisciplina(@PathVariable String id) { disciplinas.remover(id); }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoMatriculadoResponse> alunosDaDisciplina(@PathVariable String id) {
        disciplinas.buscar(id);
        return matriculas.alunosDaDisciplina(id);
    }
}
