import { useEffect, useState } from "react";
import { api } from "../../api.js";
import Aviso from "../../components/Aviso.jsx";

const vazio = { codigo: "", nome: "", creditos: 4, cursoId: "", professorId: "" };
const STATUS = { ABERTA: ["Em matrícula", "azul"], ATIVA: ["Ativa", "verde"], CANCELADA: ["Cancelada", "vermelho"] };

export default function Disciplinas() {
  const [semestres, setSemestres] = useState([]);
  const [semestreId, setSemestreId] = useState("");
  const [cursos, setCursos] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [lista, setLista] = useState([]);
  const [form, setForm] = useState(vazio);
  const [alunos, setAlunos] = useState(null);
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState("");

  useEffect(() => {
    Promise.all([api("/api/secretaria/semestres"), api("/api/secretaria/cursos"), api("/api/secretaria/professores")])
      .then(([s, c, p]) => { setSemestres(s); setCursos(c); setProfessores(p); if (s.length) setSemestreId(s[0].id); })
      .catch((e) => setErro(e.message));
  }, []);

  const carregar = () => semestreId && api(`/api/semestres/${semestreId}/disciplinas`).then(setLista).catch((e) => setErro(e.message));
  useEffect(() => { setAlunos(null); carregar(); }, [semestreId]);

  const campo = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const semestre = semestres.find((s) => s.id === semestreId);

  async function criar(e) {
    e.preventDefault();
    setErro(""); setOk("");
    try {
      await api("/api/secretaria/disciplinas", { method: "POST", body: { ...form, creditos: Number(form.creditos), semestreId } });
      setForm(vazio); setOk("Disciplina incluída no currículo.");
      carregar();
    } catch (err) { setErro(err.message); }
  }

  async function remover(d) {
    if (!window.confirm(`Excluir ${d.codigo} - ${d.nome}?`)) return;
    setErro(""); setOk("");
    try {
      await api(`/api/secretaria/disciplinas/${d.id}`, { method: "DELETE" });
      setOk("Disciplina excluída.");
      carregar();
    } catch (err) { setErro(err.message); }
  }

  async function verAlunos(d) {
    setErro("");
    try {
      setAlunos({ disciplina: d, lista: await api(`/api/secretaria/disciplinas/${d.id}/alunos`) });
    } catch (err) { setErro(err.message); }
  }

  return (
    <>
      <h1>Currículo do semestre</h1>
      <label className="seletor">Semestre
        <select value={semestreId} onChange={(e) => setSemestreId(e.target.value)}>
          {semestres.map((s) => <option key={s.id} value={s.id}>{s.rotulo}{s.encerrado ? " (encerrado)" : ""}</option>)}
        </select>
      </label>
      {semestres.length === 0 && <p className="vazio">Crie um semestre antes de montar o currículo.</p>}

      {semestre && !semestre.encerrado && (
        <form className="form-linha" onSubmit={criar}>
          <label>Código<input value={form.codigo} onChange={campo("codigo")} required /></label>
          <label>Nome<input value={form.nome} onChange={campo("nome")} required /></label>
          <label>Créditos<input type="number" min="1" value={form.creditos} onChange={campo("creditos")} required /></label>
          <label>Curso
            <select value={form.cursoId} onChange={campo("cursoId")} required>
              <option value="">Selecione</option>
              {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </label>
          <label>Professor
            <select value={form.professorId} onChange={campo("professorId")} required>
              <option value="">Selecione</option>
              {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
            </select>
          </label>
          <button>Incluir disciplina</button>
        </form>
      )}
      <Aviso erro={erro} ok={ok} />

      <div className="tabela-wrap">
        <table>
          <thead><tr><th>Código</th><th>Disciplina</th><th>Curso</th><th>Professor</th><th>Inscritos</th><th>Situação</th><th></th></tr></thead>
          <tbody>
            {lista.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td><td>{d.nome}</td><td>{d.cursoNome}</td><td>{d.professorNome}</td>
                <td>{d.inscritos}/{d.vagasMax} <small>(mín. {d.minimoParaAtivar})</small></td>
                <td><span className={`tag ${STATUS[d.status][1]}`}>{STATUS[d.status][0]}</span></td>
                <td className="acoes">
                  <button onClick={() => verAlunos(d)}>Alunos</button>
                  <button className="perigo" onClick={() => remover(d)}>Excluir</button>
                </td>
              </tr>
            ))}
            {lista.length === 0 && semestreId && <tr><td colSpan="7" className="vazio">Nenhuma disciplina neste semestre.</td></tr>}
          </tbody>
        </table>
      </div>

      {alunos && (
        <section className="painel">
          <h2>{alunos.disciplina.codigo} - {alunos.disciplina.nome}</h2>
          {alunos.lista.length === 0 ? <p className="vazio">Nenhum aluno matriculado.</p> : (
            <ul className="lista-simples">
              {alunos.lista.map((a) => <li key={a.alunoId}>{a.nome} <small>{a.registroAcademico}</small></li>)}
            </ul>
          )}
        </section>
      )}
    </>
  );
}
