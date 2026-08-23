import { useEffect, useMemo, useState } from 'react'
import { apiDelete, apiGet } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type LearningResult = { id: number; code: string; description: string; competenceCode: string; competence: string; program: string; judgments: number; approved: number; progress: number }
type LearningResultApi = { id: number; codigo: string; descripcion: string; competenciaCodigo: string; competencia: string; programa: string; juicios: number; aprobados: number; avance: number }

export default function ResultadosAprendizaje({ competenceCode }: { competenceCode?: string }) {
  const [data, setData] = useState<LearningResult[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [competence, setCompetence] = useState(competenceCode ?? 'Todas las competencias')
  const [program, setProgram] = useState('Todos los programas')
  const [deletingId, setDeletingId] = useState<number | null>(null)
  useEffect(() => {
    apiGet<LearningResultApi[]>('/resultados-aprendizaje/resumen')
      .then((items) => setData(items.map((item) => ({
        id: item.id,
        code: item.codigo,
        description: item.descripcion,
        competenceCode: item.competenciaCodigo,
        competence: item.competencia,
        program: item.programa,
        judgments: item.juicios,
        approved: item.aprobados,
        progress: item.avance,
      }))))
      .catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar resultados.'))
      .finally(() => setLoading(false))
  }, [])
  const filtered = useMemo(() => data.filter((item) => `${item.code} ${item.description}`.toLowerCase().includes(search.toLowerCase()) && (competence === 'Todas las competencias' || item.competenceCode === competence) && (program === 'Todos los programas' || item.program === program)), [data, search, competence, program])
  const competenceOptions = [...new Map(data.map((item) => [item.competenceCode, item.competence])).entries()]
  const programOptions = [...new Set(data.map((item) => item.program))].sort()

  const deleteResult = async (result: LearningResult) => {
    const confirmed = window.confirm(`¿Eliminar el resultado ${result.code}? También se eliminarán sus ${result.judgments} juicios asociados.`)
    if (!confirmed) return
    setDeletingId(result.id)
    setError('')
    try {
      await apiDelete(`/resultados-aprendizaje/${result.id}`)
      setData((current) => current.filter((item) => item.id !== result.id))
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'No fue posible eliminar el resultado.')
    } finally {
      setDeletingId(null)
    }
  }

  return <div className="content-wrapper results-page">
    <section className="page-heading"><div><p className="eyebrow">Gestión académica</p><h1>Resultados de aprendizaje</h1><p className="subtitle">Administra los resultados asociados a cada competencia.</p></div><button className="primary-button">＋ Nuevo resultado</button></section>
    <AsyncNotice loading={loading} error={error} /><section className="results-summary"><div className="summary-mini"><span className="mini-icon blue">R</span><div><span>Resultados registrados</span><strong>{data.length}</strong></div></div><div className="summary-mini"><span className="mini-icon purple">C</span><div><span>Competencias relacionadas</span><strong>{new Set(data.map((item) => item.competence)).size}</strong></div></div><div className="summary-mini"><span className="mini-icon green">%</span><div><span>Cumplimiento promedio</span><strong>{data.length ? Math.round(data.reduce((sum, item) => sum + item.progress, 0) / data.length) : 0}%</strong></div></div></section>
    <section className="panel results-list-panel"><div className="panel-heading results-heading"><div><h3>Listado de resultados</h3><p>{filtered.length} resultados encontrados</p></div><div className="result-filters"><label className="search-field"><span>⌕</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar código o descripción" /></label><select aria-label="Filtrar resultados por competencia" value={competence} onChange={(event) => setCompetence(event.target.value)}><option>Todas las competencias</option>{competenceOptions.map(([code, name]) => <option key={code} value={code}>{code} — {name}</option>)}</select><select aria-label="Filtrar resultados por programa" value={program} onChange={(event) => setProgram(event.target.value)}><option>Todos los programas</option>{programOptions.map((option) => <option key={option}>{option}</option>)}</select></div></div><div className="results-list">{filtered.map((result) => <article className="result-card" key={result.code}><div className="result-card-main"><span className="result-code">{result.code}</span><h3>{result.description}</h3><div className="result-tags"><span>Competencia: {result.competenceCode} — {result.competence}</span><span>Programa: {result.program}</span></div></div><div className="result-card-metrics"><div><span>Juicios</span><strong>{result.judgments}</strong></div><div><span>Aprobados</span><strong className="approved-text">{result.approved}</strong></div><div className="result-progress"><div><span>Avance</span><strong>{result.progress}%</strong></div><div className="track"><span style={{ width: `${result.progress}%` }} /></div></div><button className="delete-action" disabled={deletingId === result.id} onClick={() => deleteResult(result)}>{deletingId === result.id ? 'Eliminando…' : 'Eliminar'}</button></div></article>)}</div>{filtered.length === 0 && <div className="empty-state">No encontramos resultados con esos filtros.</div>}</section>
  </div>
}
