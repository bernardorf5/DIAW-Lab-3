# 🎓 Sistema de Matrículas

> [!NOTE]
> Sistema web para a secretaria de uma universidade montar o currículo de cada semestre, abrir o período de matrículas e deixar alunos e professores acompanharem tudo com login e senha.
> Laboratório 03 de DIAW, PUC Minas (Engenharia de Software, prof. João Paulo Carneiro Aramuni).

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.x-007ec6?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9+-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-6-007ec6?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white)

---

## 📚 Índice
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Modelo de Análise](#-modelo-de-análise)
  - [Atores](#atores)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
  - [Histórias de Usuário](#histórias-de-usuário)
  - [Regras de Negócio](#regras-de-negócio)
- [Projeto Estrutural](#-projeto-estrutural)
  - [Diagrama de Classes](#diagrama-de-classes)
  - [Mapa modelo para código](#mapa-modelo-para-código)
- [Arquitetura](#-arquitetura)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [API REST](#-api-rest)
- [Instalação e Execução](#-instalação-e-execução)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Decisões de Projeto](#-decisões-de-projeto)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autor](#-autor)

---

## 📝 Sobre o Projeto

Uma universidade quer informatizar suas matrículas. Hoje a secretaria precisa controlar disciplinas, professores e alunos, e ninguém sabe cedo se uma disciplina vai mesmo acontecer. Este sistema resolve isso:

- A **secretaria** monta o currículo do semestre e define o período de matrículas.
- Cada **aluno** escolhe 4 disciplinas obrigatórias e até 2 optativas, e pode cancelar enquanto o período estiver aberto.
- Ao fim do período, só viram **ativas** as disciplinas com pelo menos 3 alunos. As demais são canceladas.
- Cada disciplina aceita no máximo 60 alunos e fecha as inscrições sozinha ao lotar.
- O **sistema de cobranças** é notificado a cada mudança na inscrição do aluno.
- O **professor** consulta quem está matriculado em cada uma de suas disciplinas.

Contexto: trabalho acadêmico individual, com foco em alinhar **modelo (UML) e código**.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação:** login obrigatório com senha (BCrypt) e token JWT para alunos, professores e secretaria.
- 🗓️ **Currículo por semestre:** a secretaria cria semestres, disciplinas e o período de matrículas.
- ✅ **Matrícula com regras:** limite de 4 obrigatórias e 2 optativas, lotação de 60 e janela de datas.
- 🧮 **Encerramento do período:** ativa ou cancela disciplinas conforme o mínimo de 3 inscritos.
- 👩‍🏫 **Painel do professor:** lista de alunos por disciplina.
- 💳 **Notificação de cobrança:** porta de integração (`CobrancaGateway`) chamada a cada inscrição ou cancelamento.

---

## 🧭 Modelo de Análise

### Atores

| Ator | Papel |
|---|---|
| Secretaria | Mantém cursos, professores, alunos, currículo e período de matrículas |
| Aluno | Matricula-se e cancela matrículas dentro do período |
| Professor | Consulta alunos matriculados nas suas disciplinas |
| Sistema de Cobranças | Sistema externo, recebe a notificação após a inscrição do aluno |

### Diagrama de Casos de Uso

Fonte PlantUML em [`docs/casos-de-uso.puml`](docs/casos-de-uso.puml). Versão renderizada pelo GitHub:

```mermaid
flowchart LR
    Sec([Secretaria])
    Alu([Aluno])
    Pro([Professor])
    Cob([Sistema de Cobranças])

    subgraph Sistema["Sistema de Matrículas"]
        UC02((UC02 Gerenciar cursos))
        UC03((UC03 Gerenciar professores))
        UC04((UC04 Gerenciar alunos))
        UC05((UC05 Gerar currículo do semestre))
        UC06((UC06 Definir período de matrículas))
        UC07((UC07 Encerrar período))
        UC08((UC08 Avaliar disciplinas))
        UC09((UC09 Consultar alunos por disciplina))
        UC10((UC10 Matricular em disciplina))
        UC11((UC11 Cancelar matrícula))
        UC12((UC12 Consultar minhas matrículas))
        UC13((UC13 Validar regras))
        UC14((UC14 Notificar cobrança))
    end

    Sec --- UC02 & UC03 & UC04 & UC05 & UC06 & UC07 & UC09
    Pro --- UC09
    Alu --- UC10 & UC11 & UC12
    UC07 -. include .-> UC08
    UC07 -. include .-> UC14
    UC10 -. include .-> UC13
    UC10 -. include .-> UC14
    UC11 -. include .-> UC14
    UC14 --- Cob
```

> Todos os casos de uso exigem **UC01 Autenticar** (login e senha), representado no `.puml`.

### Histórias de Usuário

**US01 Autenticar**
Como usuário (aluno, professor ou secretaria), quero entrar com login e senha para acessar apenas as funções do meu perfil.
- Credenciais inválidas retornam erro e não revelam qual campo está errado.
- Sem login, nenhuma rota da API (exceto `/api/auth/login`) responde.
- Cada perfil só enxerga o menu e as rotas do seu papel.

**US02 Gerenciar cursos** (secretaria)
Como secretaria, quero cadastrar cursos com nome e número de créditos para organizar as disciplinas.
- Curso tem nome e créditos (mínimo 1).
- Curso com disciplinas não pode ser excluído.

**US03 Gerenciar professores** (secretaria)
Como secretaria, quero cadastrar professores com login e senha para que possam acessar o sistema.
- Login é único.
- Professor que leciona disciplinas não pode ser excluído.

**US04 Gerenciar alunos** (secretaria)
Como secretaria, quero cadastrar alunos com registro acadêmico, curso, login e senha.
- Login é único e o curso precisa existir.
- Excluir um aluno remove suas matrículas.

**US05 Gerar currículo do semestre** (secretaria)
Como secretaria, quero criar o semestre e incluir disciplinas (com curso e professor) para formar o currículo.
- Disciplina nasce com situação "Em matrícula".
- Não é possível incluir disciplinas em semestre encerrado.

**US06 Definir período de matrículas** (secretaria)
Como secretaria, quero informar início e fim das matrículas de cada semestre.
- O fim deve ser posterior ao início.
- Matrículas só funcionam dentro da janela e enquanto o semestre não estiver encerrado.

**US07 Encerrar período de matrículas** (secretaria)
Como secretaria, quero encerrar o período para definir quais disciplinas vão acontecer.
- Disciplina com 3 ou mais inscritos fica **Ativa**.
- Disciplina com menos de 3 fica **Cancelada**, e suas matrículas também.
- A cobrança é notificada para cada aluno afetado.
- Um período já encerrado não pode ser encerrado de novo.

**US08 Matricular em disciplina** (aluno)
Como aluno, quero me matricular em até 4 disciplinas obrigatórias e 2 optativas.
- Bloqueia a 5ª obrigatória e a 3ª optativa.
- Bloqueia matrícula repetida na mesma disciplina.
- Bloqueia fora do período de matrículas.
- Bloqueia disciplina com 60 inscritos ("lotada").
- A cobrança é notificada após a matrícula.

**US09 Cancelar matrícula** (aluno)
Como aluno, quero cancelar uma matrícula feita antes, enquanto o período estiver aberto.
- Só o próprio aluno cancela a sua matrícula.
- A vaga volta a ficar disponível e a cobrança é notificada.

**US10 Consultar minhas matrículas** (aluno)
Como aluno, quero ver minhas obrigatórias e optativas do semestre, em vagas (4 + 2), para saber o que ainda falta escolher.

**US11 Consultar alunos por disciplina** (professor e secretaria)
Como professor, quero ver os alunos matriculados em cada disciplina que leciono.
- Professor só acessa disciplinas próprias (a secretaria acessa todas).

### Regras de Negócio

| Código | Regra |
|---|---|
| RN01 | Aluno pode ter até **4 disciplinas obrigatórias** e **2 optativas** por semestre |
| RN02 | Matrícula e cancelamento só ocorrem dentro do **período de matrículas** |
| RN03 | Uma disciplina só fica **ativa** com **pelo menos 3** alunos ao fim do período; senão é cancelada |
| RN04 | Uma disciplina aceita no máximo **60** alunos; ao atingir, as inscrições se encerram |
| RN05 | Após a inscrição do aluno, o **sistema de cobranças é notificado** |
| RN06 | Todos os usuários têm **senha** validada no login |
| RN07 | Professores consultam os alunos matriculados em **cada disciplina** |

As constantes estão centralizadas em [`Regras.java`](backend/src/main/java/br/pucminas/matriculas/service/Regras.java).

---

## 🏗️ Projeto Estrutural

### Diagrama de Classes

Fonte PlantUML em [`docs/classes.puml`](docs/classes.puml).

```mermaid
classDiagram
    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senhaHash
        -Perfil perfil
    }
    class Aluno { -String registroAcademico
        -String cursoId }
    class Professor { -String departamento }
    class Secretaria
    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria

    class Curso { -String id
        -String nome
        -int creditos }
    class Semestre {
        -String id
        -String rotulo
        -LocalDateTime inicioMatriculas
        -LocalDateTime fimMatriculas
        -boolean encerrado
        +estaAberto(agora) boolean
    }
    class Disciplina {
        -String id
        -String codigo
        -String nome
        -int creditos
        -StatusDisciplina status
    }
    class Matricula {
        -String id
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime criadaEm
    }

    Curso "1" o-- "*" Disciplina : constituído por
    Semestre "1" o-- "*" Disciplina : currículo
    Professor "1" -- "*" Disciplina : leciona
    Aluno "1" -- "*" Matricula
    Disciplina "1" -- "*" Matricula
    Aluno "*" -- "1" Curso : cursa

    class CobrancaGateway { <<interface>>
        +notificarInscricao(alunoId, semestreId, disciplinaIds) }
    CobrancaGateway <|.. LogCobrancaGateway
    class MatriculaService
    class SemestreService
    class CobrancaService
    MatriculaService ..> CobrancaService
    SemestreService ..> CobrancaService
    CobrancaService ..> CobrancaGateway
```

### Mapa modelo para código

| Modelo | Código |
|---|---|
| Usuario, Aluno, Professor, Secretaria | `model/Usuario.java`, `Aluno.java`, `Professor.java`, `Secretaria.java` (coleção `usuarios`) |
| Curso, Semestre, Disciplina, Matricula | `model/*.java` (coleções `cursos`, `semestres`, `disciplinas`, `matriculas`) |
| Enums | `Perfil`, `TipoMatricula`, `StatusMatricula`, `StatusDisciplina` |
| UC10, UC11 (matricular e cancelar) | `service/MatriculaService.java` |
| UC07, UC08 (encerrar e avaliar) | `service/SemestreService.encerrar()` |
| UC14 (notificar cobrança) | `service/CobrancaService`, `integration/CobrancaGateway` |
| UC01 (autenticar) | `service/AuthService`, `config/SecurityConfig` |
| UC02 a UC06 | `service/CursoService`, `UsuarioService`, `SemestreService`, `DisciplinaService` |
| UC09 e US11 | `ProfessorController`, `SecretariaController` |

---

## 🧱 Arquitetura

```mermaid
flowchart LR
    UI["React + Vite<br/>(telas por perfil)"] -- "HTTP/JSON + JWT" --> C["Controllers<br/>(Spring MVC)"]
    C --> S["Services<br/>(regras de negócio)"]
    S --> R["Repositories<br/>(Spring Data MongoDB)"]
    R --> DB[("MongoDB Atlas")]
    S --> G["CobrancaGateway"] --> EXT["Sistema de Cobranças"]
    SEC["Spring Security<br/>(JWT HS256)"] -.-> C
```

Camadas no back-end: `controller` (HTTP), `service` (regras), `repository` (persistência), `model` (entidades), `dto` (contratos da API), `integration` (sistemas externos), `config` (segurança e carga inicial).

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
- **Biblioteca:** React 19 com React Router 7
- **Linguagem:** JavaScript (ES modules)
- **Estilização:** CSS puro (`src/styles.css`)
- **Estado:** Context API (sessão) e `useState`
- **Build Tool:** Vite 6

### 🖥️ Back-end
- **Linguagem:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.0.x (`spring-boot-starter-webmvc`)
- **Build:** Apache Maven
- **Banco de Dados:** MongoDB Atlas com Spring Data MongoDB
- **Autenticação:** Spring Security, BCrypt e JWT (HS256, via Nimbus)
- **Validação:** Jakarta Validation

---

## 🔌 API REST

Base: `http://localhost:8080`. Rotas protegidas exigem `Authorization: Bearer <token>`.

| Método | Rota | Perfil | Descrição |
|---|---|---|---|
| POST | `/api/auth/login` | público | Retorna token e dados do usuário |
| GET | `/api/auth/me` | autenticado | Usuário logado |
| GET | `/api/semestres/atual` | autenticado | Semestre com matrículas em andamento |
| GET | `/api/semestres/{id}/disciplinas` | autenticado | Disciplinas do semestre (com inscritos) |
| GET/POST/DELETE | `/api/secretaria/cursos` | secretaria | Cursos |
| GET/POST/DELETE | `/api/secretaria/alunos` | secretaria | Alunos |
| GET/POST/DELETE | `/api/secretaria/professores` | secretaria | Professores |
| GET/POST/DELETE | `/api/secretaria/semestres` | secretaria | Semestres e período de matrículas |
| POST | `/api/secretaria/semestres/{id}/encerrar` | secretaria | Encerra o período e avalia disciplinas |
| POST/DELETE | `/api/secretaria/disciplinas` | secretaria | Currículo |
| GET | `/api/secretaria/disciplinas/{id}/alunos` | secretaria | Alunos matriculados |
| GET/POST | `/api/aluno/matriculas` | aluno | Minhas matrículas / matricular |
| DELETE | `/api/aluno/matriculas/{id}` | aluno | Cancelar matrícula |
| GET | `/api/professor/disciplinas` | professor | Minhas disciplinas |
| GET | `/api/professor/disciplinas/{id}/alunos` | professor | Alunos de uma disciplina minha |

Erros seguem o formato `{ "mensagem": "..." }` (400 validação, 401 login, 403 acesso, 404 não encontrado, 409 regra de negócio).

---

## 🚀 Instalação e Execução

### Pré-requisitos
- JDK 25, Maven 3.9+, Node.js 20+
- Conta no MongoDB Atlas (cluster gratuito serve)

### Banco de dados (MongoDB Atlas)
1. Crie um cluster e um usuário de banco (Database Access).
2. Libere seu IP em Network Access.
3. Copie a connection string (`mongodb+srv://...`) e inclua o nome do banco, por exemplo `/matriculas`.

### Variáveis de ambiente (back-end)

| Variável | Obrigatória | Exemplo / padrão |
|---|---|---|
| `MONGODB_URI` | sim | `mongodb+srv://usuario:senha@cluster.mongodb.net/matriculas` |
| `JWT_SECRET` | recomendada | texto aleatório com 32+ caracteres |
| `CORS_ORIGINS` | não | `http://localhost:5173` |
| `ADMIN_LOGIN` / `ADMIN_SENHA` | não | `admin` / `admin123` |
| `SEED_DEMO` | não | `true` cria dados de demonstração na primeira execução |

### Back-end
```bash
cd backend
export MONGODB_URI="mongodb+srv://..."
mvn spring-boot:run
```

### Front-end
```bash
cd frontend
npm install
npm run dev
```
Em produção, defina `VITE_API_URL` (veja `frontend/.env.example`) e rode `npm run build`.

### Usuários de demonstração (`SEED_DEMO=true`)

| Perfil | Login | Senha |
|---|---|---|
| Secretaria | `admin` | `admin123` |
| Professor | `prof.ana`, `prof.carlos` | `123456` |
| Aluno | `aluno1` a `aluno4` | `123456` |

O seed cria o curso, 8 disciplinas e o semestre `2027/1` com matrículas abertas.

---

## 📁 Estrutura de Pastas

```text
sistema-matriculas/
├── README.md
├── docs/
│   ├── casos-de-uso.puml
│   └── classes.puml
├── backend/
│   ├── pom.xml
│   └── src/main/java/br/pucminas/matriculas/
│       ├── config/        SecurityConfig, DataInitializer
│       ├── controller/    Auth, Semestre, Secretaria, Aluno, Professor
│       ├── dto/           requests e responses (records)
│       ├── exception/     ApiException, GlobalExceptionHandler
│       ├── integration/   CobrancaGateway, LogCobrancaGateway
│       ├── model/         entidades e enums
│       ├── repository/    Spring Data MongoDB
│       └── service/       regras de negócio
└── frontend/
    ├── package.json
    └── src/
        ├── pages/ (Login, secretaria/, aluno/, professor/)
        ├── components/    Layout, Aviso
        ├── api.js         fetch com JWT
        └── auth.jsx       contexto de sessão
```

---

## 🧠 Decisões de Projeto

- **Hierarquia de usuários numa coleção só:** `Usuario` abstrata com `Aluno`, `Professor` e `Secretaria`, persistidos em `usuarios` (Spring Data grava `_class`).
- **Obrigatória ou optativa é da matrícula**, não da disciplina: a mesma disciplina pode ser obrigatória para um aluno e optativa para outro.
- **Cobrança notificada a cada mudança** (matricular, cancelar, encerrar período), sempre com a lista vigente de disciplinas do aluno. A integração real entra trocando `LogCobrancaGateway`.
- **JWT stateless** com o suporte nativo do Spring Security (Nimbus), sem biblioteca extra.
- **Limite de 60 vagas** validado por contagem no momento da matrícula. Em carga alta e concorrente, o ideal seria um contador atômico ou transação no Mongo.

---

## 🧪 Testes

Ainda não há testes automatizados. Próximo passo natural: testes de unidade em `MatriculaService` (limites 4/2, lotação, período fechado) e `SemestreService.encerrar` (mínimo de 3).

---

## 📖 Documentações utilizadas
- [Spring Boot](https://docs.spring.io/spring-boot/index.html) e [Spring Data MongoDB](https://spring.io/projects/spring-data-mongodb)
- [Spring Security: JWT Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
- [React](https://react.dev/) e [Vite](https://vite.dev/)

---

## 👨‍💻 Autor
**Bernardo Ramos Ferreira**
