import { useEffect, useState } from "react";
import { api, formatarData } from "../../api.js";
import Aviso from "../../components/Aviso.jsx";

const LIMITE = { OBRIGATORIA: 4, OPTATIVA: 2 };

function Vaga({ matricula, aberto, onCancelar }) {
  if (!matricula) return <div className="vaga livre">Vaga livre</div>;
  return (
    <div className="vaga cheia">
      <strong>{matricula.codigo}</strong>
      <span>{matricula.disciplinaNome}</span>
      {aberto && <button className="link" onClick={() => onCancelar(matricula)}>Cancelar matrícula</button>}
    </div>
  );
}

export default function Matriculas() {
  const [semestre, setSemestre] = useState(null);
  const [disciplinas, setDisciplinas] = useState([]);
  const [matriculas, setMatriculas] = useState([]);
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState("");
  const [semPeriodo, setSemPeriodo] = useState("");

  async function carregar() {
    try {
      const s = await api("/api/semestres/atual");
      setSemestre(s);
      const [d, m] = await Promise.all([
        api(`/api/semestres/${s.id}/disciplinas`),
        api(`/api/aluno/matriculas?semestreId=${s.id}`),
      ]);
      setDisciplinas(d);
      setMatriculas(m);
    } catch (e) {
      if (e.status === 404) setSemPeriodo(e.message);
      else setErro(e.message);
    }
  }
  useEffect(() => { carregar(); }, []);

  const doTipo = (tipo) => matriculas.filter((m) => m.tipo === tipo);
  const obrigatorias = doTipo("OBRIGATORIA");
  const optativas = doTipo("OPTATIVA");
  const aberto = semestre?.matriculasAbertas;

  async function matricular(d, tipo) {
    setErro(""); setOk("");
    try {
      await api("/api/aluno/matriculas", { method: "POST", body: { disciplinaId: d.id, tipo } });
      setOk(`Matrícula em ${d.codigo} realizada.`);
      carregar();
    } catch (e) { setErro(e.message); carregar(); }
  }

  async function cancelar(m) {
    setErro(""); setOk("");
    try {
      await api(`/api/aluno/matriculas/${m.id}`, { method: "DELETE" });
      setOk(`Matrícula em ${m.codigo} cancelada.`);
      carregar();
    } catch (e) { setErro(e.message); }
  }

  if (semPeriodo) return (<><h1>Minha matrícula</h1><p className="vazio">{semPeriodo}. Volte quando a secretaria abrir um novo período.</p></>);

  return (
    <>
      <h1>Minha matrícula{semestre ? ` em ${semestre.rotulo}` : ""}</h1>
      {semestre && (
        <p className="periodo">
          {aberto ? <span className="tag verde">Matrículas abertas</span> : <span className="tag amarelo">Fora do período</span>}
          {" "}de {formatarData(semestre.inicioMatriculas)} até {formatarData(semestre.fimMatriculas)}
        </p>
      )}
      <Aviso erro={erro} ok={ok} />

      <section className="grade" aria-label="Disciplinas escolhidas">
        <div>
          <h2>Obrigatórias <small>{obrigatorias.length}/{LIMITE.OBRIGATORIA}</small></h2>
          <div className="vagas">
            {Array.from({ length: LIMITE.OBRIGATORIA }, (_, i) => <Vaga key={i} matricula={obrigatorias[i]} aberto={aberto} onCancelar={cancelar} />)}
          </div>
        </div>
        <div>
          <h2>Optativas <small>{optativas.length}/{LIMITE.OPTATIVA}</small></h2>
          <div className="vagas">
            {Array.from({ length: LIMITE.OPTATIVA }, (_, i) => <Vaga key={i} matricula={optativas[i]} aberto={aberto} onCancelar={cancelar} />)}
          </div>
        </div>
      </section>

      <h2>Disciplinas oferecidas</h2>
      <div className="tabela-wrap">
        <table>
          <thead><tr><th>Código</th><th>Disciplina</th><th>Professor</th><th>Vagas</th><th></th></tr></thead>
          <tbody>
            {disciplinas.map((d) => {
              const jaNela = matriculas.some((m) => m.disciplinaId === d.id);
              const podeObrig = aberto && !jaNela && !d.lotada && obrigatorias.length < LIMITE.OBRIGATORIA;
              const podeOpt = aberto && !jaNela && !d.lotada && optativas.length < LIMITE.OPTATIVA;
              return (
                <tr key={d.id}>
                  <td>{d.codigo}</td><td>{d.nome}</td><td>{d.professorNome}</td>
                  <td>{d.lotada ? <span className="tag vermelho">Lotada</span> : `${d.inscritos}/${d.vagasMax}`}</td>
                  <td className="acoes">
                    {jaNela ? <span className="tag verde">Matriculado</span> : (
                      <>
                        <button disabled={!podeObrig} onClick={() => matricular(d, "OBRIGATORIA")}>Obrigatória</button>
                        <button disabled={!podeOpt} onClick={() => matricular(d, "OPTATIVA")}>Optativa</button>
                      </>
                    )}
                  </td>
                </tr>
              );
            })}
            {disciplinas.length === 0 && <tr><td colSpan="5" className="vazio">A secretaria ainda não publicou disciplinas para este semestre.</td></tr>}
          </tbody>
        </table>
      </div>
      <p className="nota">A disciplina só acontece no semestre seguinte se tiver pelo menos 3 alunos ao fim do período.</p>
    </>
  );
}
