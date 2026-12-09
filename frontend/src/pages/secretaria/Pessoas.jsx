import { useEffect, useState } from "react";
import { api } from "../../api.js";
import Aviso from "../../components/Aviso.jsx";

const vazio = { nome: "", login: "", senha: "", cursoId: "", registroAcademico: "", departamento: "" };

export default function Pessoas({ tipo }) {
  const ehAluno = tipo === "alunos";
  const titulo = ehAluno ? "Alunos" : "Professores";
  const [lista, setLista] = useState([]);
  const [cursos, setCursos] = useState([]);
  const [form, setForm] = useState(vazio);
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState("");

  const carregar = () => api(`/api/secretaria/${tipo}`).then(setLista).catch((e) => setErro(e.message));
  useEffect(() => {
    setForm(vazio); setErro(""); setOk("");
    carregar();
    if (ehAluno) api("/api/secretaria/cursos").then(setCursos).catch((e) => setErro(e.message));
  }, [tipo]);

  const campo = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome ?? "-";

  async function criar(e) {
    e.preventDefault();
    setErro(""); setOk("");
    try {
      await api(`/api/secretaria/${tipo}`, { method: "POST", body: form });
      setForm(vazio); setOk(`${ehAluno ? "Aluno" : "Professor"} cadastrado.`);
      carregar();
    } catch (err) { setErro(err.message); }
  }

  async function remover(p) {
    if (!window.confirm(`Excluir ${p.nome}?`)) return;
    setErro(""); setOk("");
    try {
      await api(`/api/secretaria/${tipo}/${p.id}`, { method: "DELETE" });
      setOk("Cadastro excluído.");
      carregar();
    } catch (err) { setErro(err.message); }
  }

  return (
    <>
      <h1>{titulo}</h1>
      <form className="form-linha" onSubmit={criar}>
        <label>Nome<input value={form.nome} onChange={campo("nome")} required /></label>
        <label>Login<input value={form.login} onChange={campo("login")} required /></label>
        <label>Senha<input type="password" minLength="6" value={form.senha} onChange={campo("senha")} required /></label>
        {ehAluno ? (
          <>
            <label>Registro acadêmico<input value={form.registroAcademico} onChange={campo("registroAcademico")} required /></label>
            <label>Curso
              <select value={form.cursoId} onChange={campo("cursoId")} required>
                <option value="">Selecione</option>
                {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
              </select>
            </label>
          </>
        ) : (
          <label>Departamento<input value={form.departamento} onChange={campo("departamento")} /></label>
        )}
        <button>Cadastrar</button>
      </form>
      <Aviso erro={erro} ok={ok} />
      <div className="tabela-wrap">
        <table>
          <thead>
            <tr><th>Nome</th><th>Login</th>{ehAluno ? <><th>Registro</th><th>Curso</th></> : <th>Departamento</th>}<th></th></tr>
          </thead>
          <tbody>
            {lista.map((p) => (
              <tr key={p.id}>
                <td>{p.nome}</td><td>{p.login}</td>
                {ehAluno ? <><td>{p.registroAcademico}</td><td>{nomeCurso(p.cursoId)}</td></> : <td>{p.departamento || "-"}</td>}
                <td className="acoes"><button className="perigo" onClick={() => remover(p)}>Excluir</button></td>
              </tr>
            ))}
            {lista.length === 0 && <tr><td colSpan="5" className="vazio">Nenhum cadastro ainda.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
