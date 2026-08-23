import { useEffect, useMemo, useState } from 'react'
import { obtenerAprendices } from '../services/aprendices'
import { apiDelete } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type Learner = {
  id: number
  initials: string
  name: string
  document: string
  ficha: string
  approved: number
  pending: number
  progress: number
  status: string
}

export default function Aprendices() {
  const [learners, setLearners] = useState<Learner[]>([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('Todos los estados')
  const [ficha, setFicha] = useState('Todas las fichas')
  const [progress, setProgress] = useState('Todos los avances')
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [deleteError, setDeleteError] = useState('')

  useEffect(() => {
    obtenerAprendices().then((data) => setLearners(data.map((item) => ({
      initials: item.nombre.split(' ').map((part) => part[0]).slice(0, 2).join('').toUpperCase(),
      id: item.id,
      name: item.nombre,
      document: item.documento,
      ficha: item.ficha || 'Sin ficha',
      approved: item.aprobados,
      pending: item.pendientes,
      progress: item.avance,
      status: item.estado || 'SIN ESTADO',
    })))).catch(() => setLearners([])).finally(() => setLoading(false))
  }, [])

  const filteredLearners = useMemo(() => learners.filter((learner) => {
    const matchesSearch = `${learner.name} ${learner.document}`.toLowerCase().includes(search.toLowerCase())
    const matchesStatus = status === 'Todos los estados' || learner.status === status
    const matchesFicha = ficha === 'Todas las fichas' || learner.ficha === ficha
    const matchesProgress = progress === 'Todos los avances'
      || (progress === 'Bajo (0–49%)' && learner.progress < 50)
      || (progress === 'Medio (50–79%)' && learner.progress >= 50 && learner.progress < 80)
      || (progress === 'Alto (80–100%)' && learner.progress >= 80)
    return matchesSearch && matchesStatus && matchesFicha && matchesProgress
  }), [learners, search, status, ficha, progress])
  const fichaOptions = [...new Set(learners.map((learner) => learner.ficha).filter((value) => value && value !== 'Sin ficha'))]
  const averageProgress = learners.length ? Math.round(learners.reduce((sum, learner) => sum + learner.progress, 0) / learners.length) : 0
  const statusOptions = [...new Set(learners.map((learner) => learner.status))].sort()
  const activeCount = learners.filter((learner) => learner.status === 'EN FORMACION').length

  const deleteLearner = async (learner: Learner) => {
    const judgments = learner.approved + learner.pending
    const confirmed = window.confirm(`¿Eliminar al aprendiz ${learner.name}? También se eliminarán sus ${judgments} juicios evaluativos.`)
    if (!confirmed) return
    setDeletingId(learner.id)
    setDeleteError('')
    try {
      await apiDelete(`/aprendices/${learner.id}`)
      setLearners((current) => current.filter((item) => item.id !== learner.id))
    } catch (reason) {
      setDeleteError(reason instanceof Error ? reason.message : 'No fue posible eliminar el aprendiz.')
    } finally {
      setDeletingId(null)
    }
  }

  return <div className="content-wrapper learners-page">
    <section className="page-heading">
      <div><p className="eyebrow">Gestión académica</p><h1>Aprendices</h1><p className="subtitle">Consulta el avance individual de los aprendices registrados.</p></div>
      <button className="primary-button">+ Nuevo aprendiz</button>
    </section>

    <AsyncNotice error={deleteError} />

    <section className="learner-summary-grid">
      <div className="summary-mini"><span className="mini-icon blue">A</span><div><span>Total aprendices</span><strong>{learners.length}</strong></div></div>
      <div className="summary-mini"><span className="mini-icon green">↗</span><div><span>Avance promedio</span><strong>{averageProgress}%</strong></div></div>
      <div className="summary-mini"><span className="mini-icon orange">!</span><div><span>En formación</span><strong>{activeCount}</strong></div></div>
    </section>

    <section className="panel learners-list-panel">
      <div className="panel-heading learners-list-heading"><div><h3>Listado de aprendices</h3><p>{loading ? 'Consultando información...' : `${filteredLearners.length} resultados encontrados`}</p></div><button className="outline-button">↓ Exportar</button></div>
      <div className="filters-row"><label className="search-field"><span>⌕</span><input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar por nombre o documento" /></label><select aria-label="Filtrar por estado" value={status} onChange={(event) => setStatus(event.target.value)}><option>Todos los estados</option>{statusOptions.map((option) => <option key={option}>{option}</option>)}</select><select aria-label="Filtrar por ficha" value={ficha} onChange={(event) => setFicha(event.target.value)}><option>Todas las fichas</option>{fichaOptions.map((option) => <option key={option}>{option}</option>)}</select><select aria-label="Filtrar por avance" value={progress} onChange={(event) => setProgress(event.target.value)}><option>Todos los avances</option><option>Bajo (0–49%)</option><option>Medio (50–79%)</option><option>Alto (80–100%)</option></select></div>
      <div className="table-wrap"><table className="learners-table"><thead><tr><th>Aprendiz</th><th>Documento</th><th>Ficha</th><th>Aprobados</th><th>Pendientes</th><th>Avance general</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>{filteredLearners.map((learner) => <tr key={learner.document}><td><div className="table-person"><div className="small-avatar">{learner.initials}</div><strong>{learner.name}</strong></div></td><td>{learner.document}</td><td>{learner.ficha}</td><td><span className="number-approved">{learner.approved}</span></td><td><span className="number-pending">{learner.pending}</span></td><td><div className="table-progress"><span>{learner.progress}%</span><div className="track"><span style={{ width: `${learner.progress}%` }} /></div></div></td><td><span className={`status-pill ${learner.status !== 'EN FORMACION' ? 'attention' : ''}`}>{learner.status}</span></td><td><div className="table-row-actions"><a className="row-action" href={`#aprendiz/${learner.id}`} aria-label={`Ver ${learner.name}`}>→</a><button className="delete-action" disabled={deletingId === learner.id} onClick={() => deleteLearner(learner)}>{deletingId === learner.id ? 'Eliminando…' : 'Eliminar'}</button></div></td></tr>)}</tbody></table></div>
      {filteredLearners.length === 0 && <div className="empty-state">No encontramos aprendices con esos filtros.</div>}
    </section>
  </div>
}
