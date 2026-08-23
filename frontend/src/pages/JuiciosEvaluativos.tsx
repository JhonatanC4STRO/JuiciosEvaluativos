import { useEffect, useMemo, useState } from 'react'
import { apiGet } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type Judgment = {
  learner: string
  initials: string
  document: string
  competence: string
  result: string
  state: 'APROBADO' | 'PENDIENTE'
  date: string
}

export default function JuiciosEvaluativos() {
  const [rows, setRows] = useState<Judgment[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [state, setState] = useState('Todos los estados')
  const [competence, setCompetence] = useState('Todas las competencias')

  useEffect(() => {
    apiGet<any[]>('/juicios').then((data) => {
      if (data.length) setRows(data.map((item) => ({
        learner: item.aprendiz?.nombres ? `${item.aprendiz.nombres} ${item.aprendiz.apellidos}` : 'Aprendiz',
        initials: 'AP', document: item.aprendiz?.documento ?? '—',
        competence: item.resultadoAprendizaje?.competencia?.nombre ?? '—',
        result: item.resultadoAprendizaje?.descripcion ?? '—', state: item.estado, date: item.fechaEvaluacion ?? '—',
      })))
    }).catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar los juicios.')).finally(() => setLoading(false))
  }, [])
  const filtered = useMemo(() => rows.filter((judgment) => {
    const text = `${judgment.learner} ${judgment.document} ${judgment.result}`.toLowerCase()
    const matchesSearch = text.includes(search.toLowerCase())
    const matchesState = state === 'Todos los estados' || judgment.state === state
    const matchesCompetence = competence === 'Todas las competencias' || judgment.competence === competence
    return matchesSearch && matchesState && matchesCompetence
  }), [rows, search, state, competence])
  const competenceOptions = [...new Set(rows.map((item) => item.competence).filter((item) => item !== '—'))].sort()

  const approved = rows.filter((item) => item.state === 'APROBADO').length
  const pending = rows.filter((item) => item.state === 'PENDIENTE').length

  return <div className="content-wrapper judgments-page">
    <section className="page-heading">
      <div><p className="eyebrow">Seguimiento académico</p><h1>Juicios evaluativos</h1><p className="subtitle">Consulta y filtra el estado de los resultados de aprendizaje.</p></div>
      <button className="primary-button">＋ Registrar juicio</button>
    </section>

    <AsyncNotice loading={loading} error={error} />
    <section className="judgment-summary-grid">
      <div className="summary-mini"><span className="mini-icon blue">J</span><div><span>Total de juicios</span><strong>{rows.length}</strong></div></div>
      <div className="summary-mini"><span className="mini-icon green">✓</span><div><span>Aprobados</span><strong>{approved}</strong></div></div>
      <div className="summary-mini"><span className="mini-icon orange">!</span><div><span>Pendientes</span><strong>{pending}</strong></div></div>
    </section>

    <section className="panel learners-list-panel">
      <div className="panel-heading learners-list-heading"><div><h3>Registro de juicios</h3><p>{filtered.length} resultados encontrados</p></div><button className="outline-button">↓ Exportar</button></div>
      <div className="filters-row judgment-filters"><label className="search-field"><span>⌕</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar aprendiz, documento o resultado" /></label><select aria-label="Filtrar juicios por estado" value={state} onChange={(event) => setState(event.target.value)}><option>Todos los estados</option><option>APROBADO</option><option>PENDIENTE</option></select><select aria-label="Filtrar juicios por competencia" value={competence} onChange={(event) => setCompetence(event.target.value)}><option>Todas las competencias</option>{competenceOptions.map((option) => <option key={option}>{option}</option>)}</select></div>
      <div className="table-wrap"><table className="judgments-table"><thead><tr><th>Aprendiz</th><th>Competencia</th><th>Resultado de aprendizaje</th><th>Estado</th><th>Fecha</th><th /></tr></thead><tbody>{filtered.map((judgment) => <tr key={`${judgment.document}-${judgment.result}`}><td><div className="table-person"><div className="small-avatar">{judgment.initials}</div><div><strong>{judgment.learner}</strong><span className="table-secondary">{judgment.document}</span></div></div></td><td>{judgment.competence}</td><td className="result-cell">{judgment.result}</td><td><span className={`status-pill ${judgment.state === 'PENDIENTE' ? 'attention' : ''}`}>{judgment.state}</span></td><td>{judgment.date}</td><td><button className="row-action">→</button></td></tr>)}</tbody></table></div>
      {filtered.length === 0 && <div className="empty-state">No encontramos juicios con esos filtros.</div>}
    </section>
  </div>
}
