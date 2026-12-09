package br.pucminas.matriculas.service;

import java.util.List;

import br.pucminas.matriculas.dto.*;
import br.pucminas.matriculas.exception.ApiException;
import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, CursoRepository cursos, DisciplinaRepository disciplinas,
                          MatriculaRepository matriculas, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.encoder = encoder;
    }

    public List<UsuarioResponse> listar(Perfil perfil) {
        return usuarios.findByPerfil(perfil).stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse criar(Perfil perfil, UsuarioRequest req) {
        if (perfil == Perfil.SECRETARIA) {
            throw ApiException.invalido("Perfil não permitido");
        }
        String login = req.login().trim();
        if (usuarios.existsByLogin(login)) {
            throw ApiException.regra("Já existe um usuário com este login");
        }
        Usuario u;
        if (perfil == Perfil.ALUNO) {
            if (vazio(req.cursoId()) || !cursos.existsById(req.cursoId())) {
                throw ApiException.invalido("Informe um curso válido para o aluno");
            }
            if (vazio(req.registroAcademico())) {
                throw ApiException.invalido("Informe o registro acadêmico do aluno");
            }
            Aluno a = new Aluno();
            a.setCursoId(req.cursoId());
            a.setRegistroAcademico(req.registroAcademico().trim());
            u = a;
        } else {
            Professor p = new Professor();
            p.setDepartamento(req.departamento());
            u = p;
        }
        u.setNome(req.nome().trim());
        u.setLogin(login);
        u.setSenhaHash(encoder.encode(req.senha()));
        return UsuarioResponse.de(usuarios.save(u));
    }

    public void remover(Perfil perfil, String id) {
        Usuario u = usuarios.findById(id).filter(x -> x.getPerfil() == perfil)
                .orElseThrow(() -> ApiException.naoEncontrado("Usuário não encontrado"));
        if (perfil == Perfil.PROFESSOR && disciplinas.existsByProfessorId(id)) {
            throw ApiException.regra("Professor ainda leciona disciplinas e não pode ser removido");
        }
        if (perfil == Perfil.ALUNO) {
            matriculas.deleteByAlunoId(id);
        }
        usuarios.delete(u);
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }
}
