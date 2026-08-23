import { useCallback, useEffect, useMemo, useState } from 'react'
import type { EChartsOption } from 'echarts'
import EChart from '../components/EChart'
import { AsyncNotice } from '../components/AsyncNotice'
import { apiGet } from '../services/api'

type Ficha = { id: number; numero: string; programa: { codigo: string; nombre: string } }
type Resultado = { id: number; codigo: string; descripcion: string; aprobados: number; pendientes: number; aprendicesPendientes: number; avance: number }
type Competencia = { id: number; codigo: string; nombre: string; resultados: Resultado[] }
type Instructor = { funcionario: string; juiciosRegistrados: number; aprobados: number; pendientes: number; aprendicesEvaluados: number; aprendicesNoActivos: number; retirados: number; trasladados: number }
type Analitica = { fichaId: number; fichaNumero: string; programaCodigo: string; programaNombre: string; aprendices: number; activos: number; noActivos: number; aprobados: number; pendientes: number; avance: number; competencias: Competencia[]; distribucion: { rango: string; aprendices: number }[]; instructores: Instructor[] }
type AprendizResultado = { id: number; documento: string; nombre: string; estadoAprendiz: string; estadoJuicio: string; fechaEvaluacion?: string; funcionarioRegistro?: string }

const short = (value: string, size = 42) => value.length > size ? `${value.slice(0, size)}…` : value
const officialName = (value: string) => value.replace(/^\s*(CC|CE|TI)?\s*\d+\s*-\s*/i, '')

export default function AnaliticaAvanzada() {
  const [fichas, setFichas] = useState<Ficha[]>([])
  const [fichaId, setFichaId] = useState<number | null>(null)
  const [data, setData] = useState<Analitica | null>(null)
  const [competencia, setCompetencia] = useState('')
  const [selected, setSelected] = useState<Resultado | null>(null)
  const [learners, setLearners] = useState<AprendizResultado[]>([])
  const [loading, setLoading] = useState(true)
  const [detailLoading, setDetailLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => { apiGet<Ficha[]>('/fichas').then(items => { setFichas(items); setFichaId(items[0]?.id ?? null) }).catch(reason => setError(reason instanceof Error ? reason.message : 'No fue posible cargar las fichas.')) }, [])
  useEffect(() => {
    if (!fichaId) { setLoading(false); return }
    setLoading(true); setError(''); setSelected(null); setCompetencia('')
    apiGet<Analitica>(`/analitica/fichas/${fichaId}`).then(setData).catch(reason => setError(reason instanceof Error ? reason.message : 'No fue posible cargar la analítica.')).finally(() => setLoading(false))
  }, [fichaId])

  const results = useMemo(() => data?.competencias.filter(item => !competencia || String(item.id) === competencia).flatMap(item => item.resultados.map(result => ({ ...result, competencia: item }))) ?? [], [data, competencia])
  const openResult = useCallback((resultId: number) => {
    if (!fichaId) return
    const result = data?.competencias.flatMap(item => item.resultados).find(item => item.id === resultId) ?? null
    if (!result) return
    setSelected(result); setDetailLoading(true); setLearners([])
    apiGet<AprendizResultado[]>(`/analitica/fichas/${fichaId}/resultados/${resultId}/aprendices`).then(setLearners).finally(() => setDetailLoading(false))
  }, [data, fichaId])

  const treemap: EChartsOption = useMemo(() => ({
    tooltip: { formatter: (p: any) => p.data?.resultId ? `<b>${p.name}</b><br/>${p.data.pending} pendientes · ${p.data.progress}% aprobado<br/>Clic para ver aprendices` : `<b>${p.name}</b>` },
    series: [{ type: 'treemap', roam: false, breadcrumb: { show: false }, nodeClick: false, visibleMin: 1,
      label: { show: true, formatter: (p: any) => `${p.name}\n${p.data?.pending ?? ''} pendientes` },
      upperLabel: { show: true, height: 28, color: '#fff', fontWeight: 700 },
      levels: [{ itemStyle: { borderWidth: 0, gapWidth: 3 } }, { upperLabel: { show: true }, itemStyle: { borderWidth: 4, borderColor: '#fff', gapWidth: 2 } }, { colorSaturation: [0.25, 0.65], itemStyle: { borderColor: '#fff', borderWidth: 1, gapWidth: 1 } }],
      data: (data?.competencias.filter(item => !competencia || String(item.id) === competencia) ?? []).map(item => ({ name: item.codigo, children: item.resultados.map(result => ({ name: result.codigo, value: Math.max(1, result.pendientes), pending: result.pendientes, progress: result.avance, resultId: result.id, itemStyle: { color: result.avance < 50 ? '#d86767' : result.avance < 80 ? '#d94f95' : '#83c797' } })) }))
    }]
  }), [data, competencia])

  const pareto: EChartsOption = useMemo(() => {
    const ordered = [...results].sort((a, b) => b.pendientes - a.pendientes).slice(0, 12)
    const total = ordered.reduce((sum, item) => sum + item.pendientes, 0); let cumulative = 0
    return { tooltip: { trigger: 'axis' }, grid: { left: 45, right: 45, top: 30, bottom: 75 }, xAxis: { type: 'category', data: ordered.map(item => item.codigo), axisLabel: { rotate: 42 } }, yAxis: [{ type: 'value', name: 'Pendientes' }, { type: 'value', name: 'Acumulado', max: 100, axisLabel: { formatter: '{value}%' } }], series: [{ type: 'bar', name: 'Pendientes', data: ordered.map(item => ({ value: item.pendientes, resultId: item.id })), itemStyle: { color: '#d94f95', borderRadius: [5, 5, 0, 0] } }, { type: 'line', name: '% acumulado', yAxisIndex: 1, smooth: true, data: ordered.map(item => total ? Math.round((cumulative += item.pendientes) * 100 / total) : 0), itemStyle: { color: '#31415f' } }] }
  }, [results])

  const bubbles: EChartsOption = useMemo(() => ({
    tooltip: { formatter: (p: any) => `<b>${p.data.name}</b><br/>${p.data.value[0]}% aprobado<br/>${p.data.value[1]} pendientes<br/>${p.data.value[2]} aprendices afectados<br/>Clic para abrir` },
    grid: { left: 50, right: 25, top: 25, bottom: 45 }, xAxis: { type: 'value', name: '% aprobación', min: 0, max: 100 }, yAxis: { type: 'value', name: 'Pendientes' },
    series: [{ type: 'scatter', data: results.map(item => ({ name: item.codigo, resultId: item.id, value: [item.avance, item.pendientes, item.aprendicesPendientes], symbolSize: Math.max(12, Math.min(50, 9 + item.aprendicesPendientes * 2)), itemStyle: { color: item.avance < 50 ? '#d86767' : item.avance < 80 ? '#d94f95' : '#83c797', opacity: .78 } })), label: { show: true, formatter: (p: any) => p.data.name, position: 'top', fontSize: 9 } }]
  }), [results])

  const distribution: EChartsOption = useMemo(() => ({ grid: { left: 40, right: 20, top: 20, bottom: 35 }, tooltip: { trigger: 'axis' }, xAxis: { type: 'category', data: data?.distribucion.map(item => item.rango) ?? [] }, yAxis: { type: 'value', minInterval: 1 }, series: [{ type: 'bar', data: data?.distribucion.map((item, index) => ({ value: item.aprendices, itemStyle: { color: ['#d86767', '#df7890', '#d94f95', '#9acfa8', '#62ad7b'][index], borderRadius: [6, 6, 0, 0] } })) ?? [] }] }), [data])

  const instructorChart: EChartsOption = useMemo(() => {
    const items = (data?.instructores ?? []).slice(0, 10).reverse()
    return { tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, legend: { top: 0 }, grid: { left: 165, right: 25, top: 38, bottom: 20 }, xAxis: { type: 'value' }, yAxis: { type: 'category', data: items.map(item => short(officialName(item.funcionario), 24)) }, series: [{ name: 'Juicios registrados', type: 'bar', data: items.map(item => item.juiciosRegistrados), itemStyle: { color: '#31415f' } }, { name: 'Aprendices no activos asociados', type: 'bar', data: items.map(item => item.aprendicesNoActivos), itemStyle: { color: '#d86767' } }] }
  }, [data])

  const chartClick = useCallback((params: any) => { if (params.data?.resultId) openResult(Number(params.data.resultId)) }, [openResult])

  return <div className="content-wrapper analytics-page">
    <section className="page-heading"><div><p className="eyebrow">Inteligencia académica</p><h1>Centro de analítica avanzada</h1><p className="subtitle">Detecta cuellos de botella y abre directamente los aprendices que requieren gestión.</p></div><div className="analytics-filters"><select value={fichaId ?? ''} onChange={event => setFichaId(Number(event.target.value))}><option value="" disabled>Selecciona una ficha</option>{fichas.map(item => <option key={item.id} value={item.id}>Ficha {item.numero} — {item.programa.codigo}</option>)}</select><select value={competencia} onChange={event => setCompetencia(event.target.value)}><option value="">Todas las competencias</option>{data?.competencias.map(item => <option value={item.id} key={item.id}>{item.codigo}</option>)}</select></div></section>
    <AsyncNotice loading={loading} error={error} />
    {data && <>
      <section className="analytics-kpis"><article><span>Avance de la ficha</span><strong>{data.avance}%</strong><small>{data.aprobados} aprobados de {data.aprobados + data.pendientes}</small></article><article><span>Aprendices</span><strong>{data.aprendices}</strong><small>{data.activos} en formación · {data.noActivos} no activos</small></article><article><span>Pendientes</span><strong>{data.pendientes}</strong><small>Juicios que requieren gestión</small></article><article><span>Funcionarios identificados</span><strong>{data.instructores.length}</strong><small>Según el registro del Excel</small></article></section>
      <section className="analytics-grid"><article className="panel analytics-wide"><div className="panel-heading"><div><h3>Mapa de carga pendiente</h3><p>Área = pendientes. Color = nivel de aprobación. Haz clic en un resultado.</p></div></div><EChart option={treemap} onClick={chartClick} className="chart-tall" /></article><article className="panel"><div className="panel-heading"><div><h3>Pareto de pendientes</h3><p>Qué resultados concentran la mayor parte del atraso.</p></div></div><EChart option={pareto} onClick={chartClick} /></article><article className="panel"><div className="panel-heading"><div><h3>Prioridad de intervención</h3><p>Arriba-izquierda: más pendientes y menor aprobación.</p></div></div><EChart option={bubbles} onClick={chartClick} /></article><article className="panel"><div className="panel-heading"><div><h3>Distribución del avance</h3><p>Permite detectar grupos rezagados, no solo el promedio.</p></div></div><EChart option={distribution} /></article><article className="panel analytics-wide"><div className="panel-heading"><div><h3>Trazabilidad por funcionario</h3><p>Juicios registrados y aprendices hoy no activos que tienen registros de ese funcionario.</p></div></div><EChart option={instructorChart} className="chart-tall" /><p className="analytics-disclaimer">Asociación documental: un aprendiz puede aparecer con varios funcionarios. Esto no atribuye su retiro o traslado a ninguna persona.</p></article></section>
      <section className="panel instructor-table"><div className="panel-heading"><div><h3>Detalle de funcionarios</h3><p>Nombres tomados directamente de “Funcionario que registró el juicio evaluativo”.</p></div></div><div className="table-wrap"><table><thead><tr><th>Funcionario</th><th>Juicios</th><th>Aprendices evaluados</th><th>Retiro voluntario</th><th>Trasladados</th></tr></thead><tbody>{data.instructores.map(item => <tr key={item.funcionario}><td><strong>{officialName(item.funcionario)}</strong><small>{item.funcionario !== officialName(item.funcionario) ? item.funcionario.replace(officialName(item.funcionario), '').replace(/\s*-\s*$/, '') : ''}</small></td><td>{item.juiciosRegistrados}</td><td>{item.aprendicesEvaluados}</td><td>{item.retirados}</td><td>{item.trasladados}</td></tr>)}</tbody></table></div></section>
    </>}
    {selected && <div className="analytics-drawer-backdrop" onClick={() => setSelected(null)}><aside className="analytics-drawer" onClick={event => event.stopPropagation()}><button className="drawer-close" onClick={() => setSelected(null)}>×</button><span className="eyebrow">Resultado {selected.codigo}</span><h2>{selected.descripcion}</h2><div className="drawer-summary"><span><b>{selected.avance}%</b> avance</span><span><b>{selected.pendientes}</b> pendientes</span><span><b>{selected.aprendicesPendientes}</b> aprendices afectados</span></div>{detailLoading ? <p>Cargando aprendices…</p> : <div className="drawer-learners">{learners.map(item => <a href={`#aprendiz/${item.id}`} key={item.id}><div><strong>{item.nombre}</strong><small>{item.documento} · {item.estadoAprendiz}</small><small>{item.funcionarioRegistro ? `Registrado por: ${officialName(item.funcionarioRegistro)}` : 'Sin funcionario registrado en el Excel'}</small></div><span className={item.estadoJuicio === 'APROBADO' ? 'status approved' : 'status pending'}>{item.estadoJuicio}</span></a>)}</div>}</aside></div>}
  </div>
}
