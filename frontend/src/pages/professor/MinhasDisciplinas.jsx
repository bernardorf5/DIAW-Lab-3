import { useEffect, useState } from "react";
import { api } from "../../api.js";
import Aviso from "../../components/Aviso.jsx";

export default function MinhasDisciplinas() {
  const [lista, setLista] = useState([]);
  const [selecionada, setSelecionada] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [erro, setErro] = useState("");

  useEffect(() => { api("/api/professor/disciplinas").then(setLista).catch((e) => setErro(e.message)); }, []);

  async function abrir(d) {
    setErro("");
    try {
      setAlunos(await api(`/api/professor/disciplinas/${d.id}/alunos`));
      setSelecionada(d);
    } catch (e) { setErro(e.message); }
  }

  return (
    <>
      <h1>Minhas disciplinas</h1>
      <Aviso erro={erro} />
      <div className="tabela-wrap">
        <table>
          <thead><tr><th>Código</th><th>Disciplina</th><th>Inscritos</th><th></th></tr></thead>
          <tbody>
            {lista.map((d) => (
              <tr key={d.id} className={selecionada?.id === d.id ? "selecionada" : ""}>
                <td>{d.codigo}</td><td>{d.nome}</td><td>{d.inscritos}/{d.vagasMax}</td>
                <td className="acoes"><button onClick={() => abrir(d)}>Ver alunos</button></td>
              </tr>
            ))}
            {lista.length === 0 && <tr><td colSpan="4" className="vazio">Você ainda não foi designado a nenhuma disciplina.</td></tr>}
          </tbody>
        </table>
      </div>
      {selecionada && (
        <section className="painel">
          <h2>Alunos de {selecionada.codigo} - {selecionada.nome}</h2>
          {alunos.length === 0 ? <p className="vazio">Nenhum aluno matriculado até agora.</p> : (
            <table>
              <thead><tr><th>Nome</th><th>Registro</th><th>Tipo</th></tr></thead>
              <tbody>
                {alunos.map((a) => (
                  <tr key={a.alunoId}><td>{a.nome}</td><td>{a.registroAcademico}</td><td>{a.tipo === "OBRIGATORIA" ? "Obrigatória" : "Optativa"}</td></tr>
                ))}
              </tbody>
            </table>
          )}
        </section>
      )}
    </>
  );
}
