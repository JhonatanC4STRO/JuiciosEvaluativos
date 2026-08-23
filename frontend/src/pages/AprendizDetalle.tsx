import { useEffect, useState } from 'react'
import { apiGet } from '../services/api'
import { AsyncNotice } from '../components/AsyncNotice'

type Judgment = { competenciaCodigo: string; competencia: string; resultadoCodigo: string; resultado: string; estado: string; fechaEvaluacion: string | null }
type Detail = { id: number; documento: string; nombre: string; ficha: string; aprobados: number; pendientes: number; avance: number; juicios: Judgment[] }

type JudgmentGroup = { code: string; name: string; items: Judgment[] }

function groupJudgments(judgments: Judgment[]): JudgmentGroup[] {
  return Object.values(judgments.reduce<Record<string, JudgmentGroup>>((groups, judgment) => {
    const key = judgment.competenciaCodigo
    if (!groups[key]) groups[key] = { code: key, name: judgment.competencia, items: [] }
    groups[key].items.push(judgment)
    return groups
  }, {}))
}

export default function AprendizDetalle({ id }: { id: number }) {
  const [detail, setDetail] = useState<Detail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  useEffect(() => { apiGet<Detail>(`/aprendices/${id}/detalle`).then(setDetail).catch((reason) => setError(reason instanceof Error ? reason.message : 'No fue posible cargar el detalle.')).finally(() => setLoading(false)) }, [id])
  if (!detail) return <div className="content-wrapper learner-detail-page"><a className="back-link" href="#aprendices">← Volver a aprendices</a><AsyncNotice loading={loading} error={error} /><div className="empty-state">{loading ? 'Cargando detalle...' : 'No se encontró el aprendiz.'}</div></div>
  const groups = groupJudgments(detail.juicios)

  return <div className="content-wrapper learner-detail-page">
    <a className="back-link" href="#aprendices">← Volver a aprendices</a>
    <AsyncNotice loading={loading} error={error} />
    <section className="profile-heading">
      <div className="profile-avatar">{detail.nombre.split(' ').map((part) => part[0]).slice(0, 2).join('')}</div>
      <div><p className="eyebrow">Perfil del aprendiz</p><h1>{detail.nombre}</h1><p className="subtitle">Documento: {detail.documento} · Ficha: {detail.ficha}</p></div>
    </section>
    <section className="detail-kpis">
      <div className="summary-mini"><span className="mini-icon green">✓</span><div><span>Juicios aprobados</span><strong>{detail.aprobados}</strong></div></div>
      <div className="summary-mini"><span className="mini-icon orange">!</span><div><span>Juicios pendientes</span><strong>{detail.pendientes}</strong></div></div>
      <div className="summary-mini"><span className="mini-icon blue">%</span><div><span>Avance general</span><strong>{detail.avance}%</strong></div></div>
    </section>
    <section className="panel detail-progress-panel">
      <div className="panel-heading"><div><h3>Avance del aprendiz</h3><p>Progreso general de resultados evaluativos.</p></div><strong className="detail-big-progress">{detail.avance}%</strong></div>
      <div className="track detail-track"><span style={{ width: `${detail.avance}%` }} /></div>
    </section>
    <section className="panel detail-judgments-panel">
      <div className="panel-heading"><div><h3>Juicios por competencia</h3><p>{groups.length} competencias · {detail.juicios.length} resultados de aprendizaje</p></div></div>
      <div className="judgment-groups">{groups.map((group) => {
        const approved = group.items.filter((item) => item.estado === 'APROBADO').length
        const pending = group.items.length - approved
        const progress = Math.round((approved * 100) / group.items.length)
        return <details className="judgment-group" key={group.code}>
          <summary>
            <div className="judgment-group-title"><span>{group.code}</span><div><strong>{group.name}</strong><small>{group.items.length} resultados de aprendizaje</small></div></div>
            <div className="judgment-group-stats"><span className="approved-count">{approved} aprobados</span><span className="pending-count">{pending} pendientes</span><strong>{progress}%</strong><i>⌄</i></div>
          </summary>
          <div className="judgment-results">{group.items.map((item) => <article className="judgment-result" key={item.resultadoCodigo}>
            <div className="judgment-result-main"><span className="result-code">{item.resultadoCodigo}</span><h4>{item.resultado}</h4></div>
            <div className="judgment-result-meta"><span className={`status-pill ${item.estado === 'PENDIENTE' ? 'attention' : ''}`}>{item.estado}</span><span className="evaluation-date">Fecha: {item.fechaEvaluacion ?? 'Pendiente'}</span></div>
          </article>)}</div>
        </details>
      })}</div>
    </section>
  </div>
}
