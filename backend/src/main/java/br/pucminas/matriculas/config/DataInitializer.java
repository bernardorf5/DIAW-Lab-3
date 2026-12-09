package br.pucminas.matriculas.config;

import java.time.LocalDateTime;
import java.util.List;

import br.pucminas.matriculas.model.*;
import br.pucminas.matriculas.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria a secretaria inicial e, opcionalmente, dados de demonstração. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final SemestreRepository semestres;
    private final DisciplinaRepository disciplinas;
    private final PasswordEncoder encoder;

    @Value("${app.seed.admin-login}") private String adminLogin;
    @Value("${app.seed.admin-senha}") private String adminSenha;
    @Value("${app.seed.admin-nome}") private String adminNome;
    @Value("${app.seed.demo}") private boolean demo;

    public DataInitializer(UsuarioRepository usuarios, CursoRepository cursos, SemestreRepository semestres,
                           DisciplinaRepository disciplinas, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.semestres = semestres;
        this.disciplinas = disciplinas;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarios.existsByLogin(adminLogin)) {
            Secretaria s = new Secretaria();
            s.setNome(adminNome);
            s.setLogin(adminLogin);
            s.setSenhaHash(encoder.encode(adminSenha));
            usuarios.save(s);
            log.info("Secretaria inicial criada (login: {})", adminLogin);
        }
        if (demo && cursos.count() == 0) {
            semearDemo();
        }
    }

    private void semearDemo() {
        Curso curso = new Curso();
        curso.setNome("Engenharia de Software");
        curso.setCreditos(240);
        curso = cursos.save(curso);

        Professor ana = professor("prof.ana", "Ana Souza", "Computação");
        Professor carlos = professor("prof.carlos", "Carlos Lima", "Sistemas de Informação");

        for (int i = 1; i <= 4; i++) {
            Aluno a = new Aluno();
            a.setNome("Aluno " + i);
            a.setLogin("aluno" + i);
            a.setSenhaHash(encoder.encode("123456"));
            a.setRegistroAcademico("2026000" + i);
            a.setCursoId(curso.getId());
            usuarios.save(a);
        }

        Semestre sem = new Semestre();
        sem.setRotulo("2027/1");
        sem.setInicioMatriculas(LocalDateTime.now().minusDays(1));
        sem.setFimMatriculas(LocalDateTime.now().plusDays(30));
        sem.setEncerrado(false);
        sem = semestres.save(sem);

        String[][] grade = {
            {"ES101", "Algoritmos e Estruturas de Dados"}, {"ES102", "Banco de Dados"},
            {"ES103", "Engenharia de Requisitos"}, {"ES104", "Desenvolvimento Web"},
            {"ES201", "Redes de Computadores"}, {"ES202", "Inteligência Artificial"},
            {"ES203", "Computação Gráfica"}, {"ES204", "Segurança da Informação"}
        };
        for (int i = 0; i < grade.length; i++) {
            Disciplina d = new Disciplina();
            d.setCodigo(grade[i][0]);
            d.setNome(grade[i][1]);
            d.setCreditos(4);
            d.setCursoId(curso.getId());
            d.setProfessorId(i % 2 == 0 ? ana.getId() : carlos.getId());
            d.setSemestreId(sem.getId());
            d.setStatus(StatusDisciplina.ABERTA);
            disciplinas.save(d);
        }
        log.info("Dados de demonstração criados (alunos aluno1..aluno4, professores prof.ana e prof.carlos, senha 123456)");
    }

    private Professor professor(String login, String nome, String departamento) {
        Professor p = new Professor();
        p.setNome(nome);
        p.setLogin(login);
        p.setSenhaHash(encoder.encode("123456"));
        p.setDepartamento(departamento);
        return usuarios.save(p);
    }
}
