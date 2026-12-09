package br.pucminas.matriculas.controller;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aluno/matriculas")
public class AlunoController {

    private final MatriculaService matriculas;

    public AlunoController(MatriculaService matriculas) {
        this.matriculas = matriculas;
    }

    @GetMapping
    public List<MatriculaResponse> minhas(@AuthenticationPrincipal Jwt jwt, @RequestParam String semestreId) {
        return matriculas.listarDoAluno(jwt.getSubject(), semestreId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MatriculaRequest req) {
        return matriculas.matricular(jwt.getSubject(), req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        matriculas.cancelar(jwt.getSubject(), id);
    }
}
