import { createContext, useContext, useState } from "react";
import { api, sessao } from "./api.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => sessao.ler());

  async function entrar(login, senha) {
    const dados = await api("/api/auth/login", { method: "POST", body: { login, senha } });
    sessao.salvar(dados);
    setUsuario(dados);
    return dados;
  }

  function sair() {
    sessao.limpar();
    setUsuario(null);
  }

  return <AuthContext.Provider value={{ usuario, entrar, sair }}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);

export const rotaInicial = (perfil) =>
  ({ ALUNO: "/aluno", PROFESSOR: "/professor", SECRETARIA: "/secretaria/semestres" })[perfil] ?? "/login";
