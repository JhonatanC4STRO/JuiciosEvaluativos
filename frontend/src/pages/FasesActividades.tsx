import { useEffect, useState } from 'react'
import { apiGet } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type Phase = { id: string; name: string; order: string; description: string; activities: number; results: number; progress: number; learners: number }
type Activity = { id: number; name: string; description: string; results: number; progress: number; phaseId: string }

export default function FasesActividades() {
  const [phases, setPhases] = useState<Phase[]>([])
  const [activities, setActivities] = useState<Activity[]>([])
  const [selectedPhase, setSelectedPhase] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([apiGet<any[]>('/fases'), apiGet<any[]>('/actividades')]).then(([phaseResponse, activityResponse]) => {
      const mappedActivities = activityResponse.map((item) => ({ id: item.id, name: item.nombre, description: 'Actividad del proyecto formativo.', results: 0, progress: 0, phaseId: String(item.fase?.id ?? '') }))
      const mappedPhases = phaseResponse.map((item, index) => ({ id: String(item.id), name: item.nombre, order: String(item.orden ?? index + 1).padStart(2, '0'), description: 'Fase del proyecto formativo.', activities: mappedActivities.filter((a) => a.phaseId === String(item.id)).length, results: 0, progress: 0, learners: 0 }))
      setActivities(mappedActivities); setPhases(mappedPhases); setSelectedPhase(mappedPhases[0]?.id ?? '')
    }).catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar las fases.')).finally(() => setLoading(false))
  }, [])

  const phase = phases.find((item) => item.id === selectedPhase)
  const phaseActivities = activities.filter((item) => item.phaseId === selectedPhase)
  if (!phase) return <div className="content-wrapper phases-page"><section className="page-heading"><div><p className="eyebrow">Proyecto formativo</p><h1>Fases y actividades</h1><p className="subtitle">{loading ? 'Consultando fases...' : 'No hay fases registradas en la base de datos.'}</p></div><button className="primary-button">＋ Nueva fase</button></section><AsyncNotice loading={loading} error={error} /><div className="empty-state">{loading ? 'Cargando...' : 'Crea una fase para comenzar a relacionar actividades y resultados.'}</div></div>

  return <div className="content-wrapper phases-page"><section className="page-heading"><div><p className="eyebrow">Proyecto formativo</p><h1>Fases y actividades</h1><p className="subtitle">Relaciona actividades y resultados de aprendizaje del proyecto.</p></div><button className="primary-button">＋ Nueva fase</button></section><AsyncNotice loading={loading} error={error} /><section className="phases-summary"><div className="summary-mini"><span className="mini-icon blue">F</span><div><span>Fases registradas</span><strong>{phases.length}</strong></div></div><div className="summary-mini"><span className="mini-icon purple">A</span><div><span>Actividades vinculadas</span><strong>{activities.length}</strong></div></div><div className="summary-mini"><span className="mini-icon green">%</span><div><span>Cumplimiento general</span><strong>—</strong></div></div></section><section className="phase-layout"><article className="panel phase-list-panel"><div className="panel-heading"><div><h3>Fases del proyecto</h3><p>Selecciona una fase para ver sus actividades.</p></div></div><div className="phase-list">{phases.map((item) => <button className={`phase-item ${item.id === selectedPhase ? 'selected' : ''}`} key={item.id} onClick={() => setSelectedPhase(item.id)}><span className="phase-order">{item.order}</span><span className="phase-item-main"><strong>{item.name}</strong><small>{item.activities} actividades · {item.results} resultados</small><span className="track"><span style={{ width: `${item.progress}%` }} /></span></span><strong className="phase-progress">{item.progress || '—'}{item.progress ? '%' : ''}</strong></button>)}</div></article><article className="panel phase-detail-panel"><div className="panel-heading"><div><p className="eyebrow">Fase {phase.order}</p><h3>{phase.name}</h3><p>{phase.description}</p></div></div><div className="phase-detail-stats"><div><span>Cumplimiento</span><strong>—</strong></div><div><span>Resultados</span><strong>{phase.results}</strong></div><div><span>Aprendices aprobados</span><strong>—</strong></div></div><div className="activities-heading"><h4>Actividades asociadas</h4><button className="outline-button">＋ Actividad</button></div><div className="activity-list">{phaseActivities.length ? phaseActivities.map((activity) => <div className="activity-item" key={activity.id}><div className="activity-info"><strong>{activity.name}</strong><span>{activity.description}</span><small>{activity.results} resultados asociados</small></div><div className="activity-progress"><strong>—</strong></div></div>) : <div className="empty-state">No hay actividades asociadas a esta fase.</div>}</div></article></section></div>
}
