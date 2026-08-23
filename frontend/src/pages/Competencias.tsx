import { useEffect, useMemo, useState } from 'react'
import { apiGet } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type Competency = { code: string; name: string; program: string; results: number; approved: number; learners: number }
type CompetencyApi = { codigo: string; nombre: string; programa: string; resultados: number; aprobacion: number; aprendices: number }

export default function Competencias() {
  const [data, setData] = useState<Competency[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [program, setProgram] = useState('Todos los programas')
  useEffect(() => {
    apiGet<CompetencyApi[]>('/competencias/resumen')
      .then((items) => setData(items.map((item) => ({
        code: item.codigo,
        name: item.nombre,
        program: item.programa,
        results: item.resultados,
        approved: item.aprobacion,
        learners: item.aprendices,
      }))))
      .catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar competencias.'))
      .finally(() => setLoading(false))
  }, [])
  const filtered = useMemo(() => data.filter((item) => `${item.code} ${item.name}`.toLowerCase().includes(search.toLowerCase()) && (program === 'Todos los programas' || item.program === program)), [data, search, program])
  const programOptions = [...new Set(data.map((item) => item.program))].sort()

  return <div className="content-wrapper competencies-page">
    <section className="page-heading"><div><p className="eyebrow">Gestión académica</p><h1>Competencias</h1><p className="subtitle">Consulta las competencias y el avance asociado en cada programa.</p></div><button className="primary-button">＋ Nueva competencia</button></section>
    <AsyncNotice loading={loading} error={error} /><section className="competency-summary"><div className="summary-mini"><span className="mini-icon blue">C</span><div><span>Competencias registradas</span><strong>{data.length}</strong></div></div><div className="summary-mini"><span className="mini-icon purple">R</span><div><span>Resultados asociados</span><strong>{data.reduce((sum, item) => sum + item.results, 0)}</strong></div></div><div className="summary-mini"><span className="mini-icon green">%</span><div><span>Aprobación promedio</span><strong>{data.length ? Math.round(data.reduce((sum, item) => sum + item.approved, 0) / data.length) : 0}%</strong></div></div></section>
    <section className="panel competencies-list-panel"><div className="panel-heading competency-heading"><div><h3>Listado de competencias</h3><p>{filtered.length} competencias encontradas</p></div><div className="competency-filters"><label className="search-field"><span>⌕</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar por código o nombre" /></label><select value={program} onChange={(event) => setProgram(event.target.value)}><option>Todos los programas</option>{programOptions.map((option) => <option key={option}>{option}</option>)}</select></div></div><div className="competency-cards">{filtered.map((item) => <article className="competency-card" key={item.code}><div className="competency-card-header"><span className="competency-code">{item.code}</span><button className="more-button">•••</button></div><h3>{item.name}</h3><span className="program-tag">Programa: {item.program}</span><div className="competency-data"><div><span>Resultados</span><strong>{item.results}</strong></div><div><span>Aprendices</span><strong>{item.learners}</strong></div><div><span>Aprobación</span><strong>{item.approved}%</strong></div></div><div className="competency-progress"><div className="track"><span style={{ width: `${item.approved}%` }} /></div><a href={`#resultados/${item.code}`}>Ver resultados asociados →</a></div></article>)}</div>{filtered.length === 0 && <div className="empty-state">No encontramos competencias con esos filtros.</div>}</section>
  </div>
}
