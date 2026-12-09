import { NavLink, Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../auth.jsx";

const MENUS = {
  SECRETARIA: [
    ["/secretaria/semestres", "Semestres"],
    ["/secretaria/disciplinas", "Disciplinas"],
    ["/secretaria/cursos", "Cursos"],
    ["/secretaria/alunos", "Alunos"],
    ["/secretaria/professores", "Professores"],
  ],
  ALUNO: [["/aluno", "Minha matrícula"]],
  PROFESSOR: [["/professor", "Minhas disciplinas"]],
};

const ROTULO = { SECRETARIA: "Secretaria", ALUNO: "Aluno", PROFESSOR: "Professor" };

export default function Layout() {
  const { usuario, sair } = useAuth();
  if (!usuario) return <Navigate to="/login" replace />;

  return (
    <div className="app">
      <aside className="lateral">
        <div className="marca">Matrículas</div>
        <nav>
          {MENUS[usuario.perfil].map(([para, texto]) => (
            <NavLink key={para} to={para} className={({ isActive }) => (isActive ? "ativo" : "")}>
              {texto}
            </NavLink>
          ))}
        </nav>
        <div className="usuario">
          <strong>{usuario.nome}</strong>
          <span>{ROTULO[usuario.perfil]}</span>
          <button className="link" onClick={sair}>Sair</button>
        </div>
      </aside>
      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  );
}
