import { useEffect, useState } from "react";
import { api, formatarData } from "../../api.js";
import Aviso from "../../components/Aviso.jsx";

const vazio = { rotulo: "", inicioMatriculas: "", fimMatriculas: "" };

export default function Semestres() {
  const [lista, setLista] = useState([]);
  const [form, setForm] = useState(vazio);
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState("");

  const carregar = () => api("/api/secretaria/semestres").then(setLista).catch((e) => setErro(e.message));
  useEffect(() => { carregar(); }, []);

  async function executar(acao, mensagemOk) {
    setErro(""); setOk("");
    try {
      await acao();
      setOk(mensagemOk);
      await carregar();
    } catch (e) {
      setErro(e.message);
    }
  }

  const criar = (e) => {
    e.preventDefault();
    executar(async () => {
      await api("/api/secretaria/semestres", { method: "POST", body: form });
      setForm(vazio);
    }, "Semestre criado.");
  };

  const encerrar = (s) => {
    if (!window.confirm(`Encerrar as matrículas de ${s.rotulo}? Disciplinas com menos de 3 alunos serão canceladas.`)) return;
    executar(() => api(`/api/secretaria/semestres/${s.id}/encerrar`, { method: "POST" }), "Período encerrado e disciplinas avaliadas.");
  };

  const remover = (s) => {
    if (!window.confirm(`Excluir o semestre ${s.rotulo}?`)) return;
    executar(() => api(`/api/secretaria/semestres/${s.id}`, { method: "DELETE" }), "Semestre excluído.");
  };

  return (
    <>
      <h1>Semestres e períodos de matrícula</h1>
      <form className="form-linha" onSubmit={criar}>
        <label>Semestre
          <input value={form.rotulo} onChange={(e) => setForm({ ...form, rotulo: e.target.value })} placeholder="2027/1" required />
        </label>
        <label>Início das matrículas
          <input type="datetime-local" value={form.inicioMatriculas} onChange={(e) => setForm({ ...form, inicioMatriculas: e.target.value })} required />
        </label>
        <label>Fim das matrículas
          <input type="datetime-local" value={form.fimMatriculas} onChange={(e) => setForm({ ...form, fimMatriculas: e.target.value })} required />
        </label>
        <button>Criar semestre</button>
      </form>
      <Aviso erro={erro} ok={ok} />
      <div className="tabela-wrap">
        <table>
          <thead><tr><th>Semestre</th><th>Início</th><th>Fim</th><th>Situação</th><th></th></tr></thead>
          <tbody>
            {lista.map((s) => (
              <tr key={s.id}>
                <td>{s.rotulo}</td>
                <td>{formatarData(s.inicioMatriculas)}</td>
                <td>{formatarData(s.fimMatriculas)}</td>
                <td>
                  {s.encerrado ? <span className="tag cinza">Encerrado</span>
                    : s.matriculasAbertas ? <span className="tag verde">Matrículas abertas</span>
                    : <span className="tag amarelo">Fora do período</span>}
                </td>
                <td className="acoes">
                  {!s.encerrado && <button onClick={() => encerrar(s)}>Encerrar período</button>}
                  <button className="perigo" onClick={() => remover(s)}>Excluir</button>
                </td>
              </tr>
            ))}
            {lista.length === 0 && <tr><td colSpan="5" className="vazio">Nenhum semestre criado. Cadastre o primeiro acima.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
