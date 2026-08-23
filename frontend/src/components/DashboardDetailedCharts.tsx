import { useEffect, useState } from 'react'
import { apiGet } from '../services/api'
import { AsyncNotice } from './AsyncNotice'

type Competence = { nombre: string; avance: number; aprobados: number; pendientes: number }
type Phase = { nombre: string; avance: number; aprobados: number; pendientes: number }
type Trend = { mes: string; aprobados: number; pendientes: number; total: number }

export default function DashboardDetailedCharts() {
  const [competencies, setCompetencies] = useState<Competence[]>([])
  const [phases, setPhases] = useState<Phase[]>([])
  const [trend, setTrend] = useState<Trend[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([apiGet<Competence[]>('/dashboard/competencias'), apiGet<Phase[]>('/dashboard/fases'), apiGet<Trend[]>('/dashboard/tendencia-mensual')])
      .then(([competenceData, phaseData, trendData]) => { setCompetencies(competenceData); setPhases(phaseData); setTrend(trendData) })
      .catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar las gráficas detalladas.'))
      .finally(() => setLoading(false))
  }, [])

  return <>
    <AsyncNotice loading={loading} error={error} />
    <section className="dashboard-grid real-charts-grid">
      <article className="panel real-chart-panel"><div className="panel-heading"><div><h3>Aprobación por competencia</h3><p>Porcentaje calculado sobre juicios reales.</p></div></div>{competencies.length ? <div className="real-bars">{competencies.map((item) => <div className="real-bar-row" key={item.nombre}><div><span>{item.nombre}</span><strong>{item.avance}%</strong></div><div className="track"><span style={{ width: `${item.avance}%` }} /></div></div>)}</div> : <div className="empty-state">No hay juicios asociados a competencias.</div>}</article>
      <article className="panel real-chart-panel"><div className="panel-heading"><div><h3>Cumplimiento por fase</h3><p>Resultados relacionados con actividades.</p></div></div>{phases.length ? <div className="phase-real-bars">{phases.map((item) => <div className="phase-real-column" key={item.nombre}><strong>{item.avance}%</strong><div className="phase-real-track"><span style={{ height: `${item.avance}%` }} /></div><small>{item.nombre}</small></div>)}</div> : <div className="empty-state">No hay resultados relacionados con fases.</div>}</article>
    </section>
    <section className="panel real-chart-panel trend-panel"><div className="panel-heading"><div><h3>Tendencia mensual de juicios</h3><p>Comparación de juicios aprobados y pendientes por fecha de evaluación.</p></div></div>{trend.length ? <div className="trend-bars">{trend.map((item) => { const max = Math.max(...trend.map((row) => row.total), 1); return <div className="trend-column" key={item.mes}><div className="trend-stack"><span className="trend-approved" style={{ height: `${item.aprobados / max * 100}%` }} /><span className="trend-pending" style={{ height: `${item.pendientes / max * 100}%` }} /></div><strong>{item.total}</strong><small>{item.mes}</small></div> })}</div> : <div className="empty-state">No hay juicios con fecha de evaluación.</div>}<div className="chart-legend"><span><i className="dot approved" /> Aprobados</span><span><i className="dot pending" /> Pendientes</span></div></section>
  </>
}
