import { useEffect, useMemo, useState } from 'react'
import { apiGet } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type Phase = {
  nombre: string
  resultados: number
  aprobados: number
  pendientes: number
  avance: number
}

export default function DashboardFases() {
  const [phases, setPhases] = useState<Phase[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    apiGet<Phase[]>('/dashboard/fases')
      .then(setPhases)
      .catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar el dashboard de fases.'))
      .finally(() => setLoading(false))
  }, [])

  const totals = useMemo(() => {
    const approved = phases.reduce((sum, phase) => sum + phase.aprobados, 0)
    const pending = phases.reduce((sum, phase) => sum + phase.pendientes, 0)
    const total = approved + pending
    return { approved, pending, progress: total ? Math.round(approved * 100 / total) : 0 }
  }, [phases])

  return <div className="content-wrapper phase-dashboard-page">
    <section className="page-heading"><div><p className="eyebrow">Proyecto formativo</p><h1>Dashboard de fases</h1><p className="subtitle">Visualiza el cumplimiento real del proyecto formativo por fase.</p></div></section>
    <AsyncNotice loading={loading} error={error} />
    <section className="phase-dashboard-kpis">
      <div className="summary-mini"><span className="mini-icon blue">%</span><div><span>Cumplimiento general</span><strong>{totals.progress}%</strong></div></div>
      <div className="summary-mini"><span className="mini-icon green">✓</span><div><span>Juicios aprobados</span><strong>{totals.approved}</strong></div></div>
      <div className="summary-mini"><span className="mini-icon orange">!</span><div><span>Juicios pendientes</span><strong>{totals.pending}</strong></div></div>
    </section>

    <section className="panel phase-chart-panel"><div className="panel-heading"><div><h3>Cumplimiento por fase</h3><p>Porcentaje calculado con los juicios registrados.</p></div></div>{phases.length ? <div className="phase-bars">{phases.map((phase, index) => <div className="phase-bar-group" key={phase.nombre}><div className="phase-bar-value">{phase.avance}%</div><div className="phase-bar-track"><span className={`phase-bar-fill ${['blue', 'purple', 'orange', 'red'][index % 4]}`} style={{ height: `${phase.avance}%` }} /></div><strong>{phase.nombre}</strong><small>{phase.aprobados}/{phase.aprobados + phase.pendientes} juicios aprobados</small></div>)}</div> : <div className="empty-state">No hay resultados relacionados con fases.</div>}</section>

    <section className="panel phase-table-panel"><div className="panel-heading"><div><h3>Detalle de cumplimiento</h3><p>Datos consultados desde la base de datos.</p></div></div><div className="table-wrap"><table className="phase-dashboard-table"><thead><tr><th>Fase</th><th>Resultados asociados</th><th>Aprobados</th><th>Pendientes</th><th>Avance</th></tr></thead><tbody>{phases.map((phase, index) => <tr key={phase.nombre}><td><div className="phase-table-name"><span className={`phase-dot ${['blue', 'purple', 'orange', 'red'][index % 4]}`} /><strong>{phase.nombre}</strong></div></td><td>{phase.resultados}</td><td><span className="number-approved">{phase.aprobados}</span></td><td><span className="number-pending">{phase.pendientes}</span></td><td><div className="table-progress"><span>{phase.avance}%</span><div className="track"><span style={{ width: `${phase.avance}%` }} /></div></div></td></tr>)}</tbody></table></div>{!loading && !error && phases.length === 0 && <div className="empty-state">Aún no hay fases con juicios registrados.</div>}</section>
  </div>
}
