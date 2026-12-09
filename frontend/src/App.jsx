import { Navigate, Route, Routes } from "react-router-dom";
import { rotaInicial, useAuth } from "./auth.jsx";
import Layout from "./components/Layout.jsx";
import Login from "./pages/Login.jsx";
import Semestres from "./pages/secretaria/Semestres.jsx";
import Cursos from "./pages/secretaria/Cursos.jsx";
import Pessoas from "./pages/secretaria/Pessoas.jsx";
import Disciplinas from "./pages/secretaria/Disciplinas.jsx";
import Matriculas from "./pages/aluno/Matriculas.jsx";
import MinhasDisciplinas from "./pages/professor/MinhasDisciplinas.jsx";

function Protegida({ perfil, children }) {
  const { usuario } = useAuth();
  if (!usuario) return <Navigate to="/login" replace />;
  if (usuario.perfil !== perfil) return <Navigate to={rotaInicial(usuario.perfil)} replace />;
  return children;
}

export default function App() {
  const { usuario } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to={rotaInicial(usuario.perfil)} replace /> : <Login />} />
      <Route element={<Layout />}>
        <Route path="/secretaria/semestres" element={<Protegida perfil="SECRETARIA"><Semestres /></Protegida>} />
        <Route path="/secretaria/cursos" element={<Protegida perfil="SECRETARIA"><Cursos /></Protegida>} />
        <Route path="/secretaria/disciplinas" element={<Protegida perfil="SECRETARIA"><Disciplinas /></Protegida>} />
        <Route path="/secretaria/alunos" element={<Protegida perfil="SECRETARIA"><Pessoas tipo="alunos" /></Protegida>} />
        <Route path="/secretaria/professores" element={<Protegida perfil="SECRETARIA"><Pessoas tipo="professores" /></Protegida>} />
        <Route path="/aluno" element={<Protegida perfil="ALUNO"><Matriculas /></Protegida>} />
        <Route path="/professor" element={<Protegida perfil="PROFESSOR"><MinhasDisciplinas /></Protegida>} />
      </Route>
      <Route path="*" element={<Navigate to={usuario ? rotaInicial(usuario.perfil) : "/login"} replace />} />
    </Routes>
  );
}
