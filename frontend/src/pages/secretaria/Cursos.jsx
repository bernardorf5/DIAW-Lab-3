import { useEffect, useState } from "react";
import { api } from "../../api.js";
import Aviso from "../../components/Aviso.jsx";

export default function Cursos() {
  const [lista, setLista] = useState([]);
  const [nome, setNome] = useState("");
  const [creditos, setCreditos] = useState("");
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState("");

  const carregar = () => api("/api/secretaria/cursos").then(setLista).catch((e) => setErro(e.message));
  useEffect(() => { carregar(); }, []);

  async function criar(e) {
    e.preventDefault();
    setErro(""); setOk("");
    try {
      await api("/api/secretaria/cursos", { method: "POST", body: { nome, creditos: Number(creditos) } });
      setNome(""); setCreditos(""); setOk("Curso criado.");
      carregar();
    } catch (err) { setErro(err.message); }
  }

  async function remover(c) {
    if (!window.confirm(`Excluir o curso ${c.nome}?`)) return;
    setErro(""); setOk("");
    try {
      await api(`/api/secretaria/cursos/${c.id}`, { method: "DELETE" });
      setOk("Curso excluído.");
      carregar();
    } catch (err) { setErro(err.message); }
  }

  return (
    <>
      <h1>Cursos</h1>
      <form className="form-linha" onSubmit={criar}>
        <label>Nome<input value={nome} onChange={(e) => setNome(e.target.value)} required /></label>
        <label>Créditos<input type="number" min="1" value={creditos} onChange={(e) => setCreditos(e.target.value)} required /></label>
        <button>Criar curso</button>
      </form>
      <Aviso erro={erro} ok={ok} />
      <div className="tabela-wrap">
        <table>
          <thead><tr><th>Curso</th><th>Créditos</th><th></th></tr></thead>
          <tbody>
            {lista.map((c) => (
              <tr key={c.id}>
                <td>{c.nome}</td><td>{c.creditos}</td>
                <td className="acoes"><button className="perigo" onClick={() => remover(c)}>Excluir</button></td>
              </tr>
            ))}
            {lista.length === 0 && <tr><td colSpan="3" className="vazio">Nenhum curso cadastrado.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
