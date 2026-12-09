import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { rotaInicial, useAuth } from "../auth.jsx";
import Aviso from "../components/Aviso.jsx";

export default function Login() {
  const { entrar } = useAuth();
  const navegar = useNavigate();
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  async function enviar(e) {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const dados = await entrar(login, senha);
      navegar(rotaInicial(dados.perfil), { replace: true });
    } catch (err) {
      setErro(err.message);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="login">
      <form onSubmit={enviar} className="login-card">
        <h1>Sistema de Matrículas</h1>
        <p className="sub">Entre com seu login e senha.</p>
        <label>
          Login
          <input value={login} onChange={(e) => setLogin(e.target.value)} autoComplete="username" required autoFocus />
        </label>
        <label>
          Senha
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} autoComplete="current-password" required />
        </label>
        <Aviso erro={erro} />
        <button disabled={enviando}>{enviando ? "Entrando..." : "Entrar"}</button>
      </form>
    </div>
  );
}
