import { lazy, Suspense, useEffect, useState } from 'react'
import Aprendices from './pages/Aprendices'
import JuiciosEvaluativos from './pages/JuiciosEvaluativos'
import Importaciones from './pages/Importaciones'
import ProgramasFichas from './pages/ProgramasFichas'
import Competencias from './pages/Competencias'
import ResultadosAprendizaje from './pages/ResultadosAprendizaje'
import FasesActividades from './pages/FasesActividades'
import DashboardFases from './pages/DashboardFases'
import AprendizDetalle from './pages/AprendizDetalle'
import { apiGet, AuthUser, currentUser, logout } from './services/api'
import { AsyncNotice } from './components/AsyncNotice'
import DashboardDetailedCharts from './components/DashboardDetailedCharts'
import Login from './pages/Login'

const AnaliticaAvanzada = lazy(() => import('./pages/AnaliticaAvanzada'))

const indicators = [
  { label: 'Aprendices', value: '0', detail: '', tone: 'blue', icon: 'A' },
  { label: 'Juicios registrados', value: '0', detail: '', tone: 'purple', icon: 'J' },
  { label: 'Juicios aprobados', value: '0', detail: '', tone: 'green', icon: '✓' },
  { label: 'Pendientes', value: '0', detail: '', tone: 'orange', icon: '!' },
]

const competencies: Array<{ name: string; value: number }> = []
const learners: Array<{ initials: string; name: string; document: string; approved: number; pending: number; progress: number }> = []

function App() {
  const [user, setUser] = useState<AuthUser | null>(null)
  const [authLoading, setAuthLoading] = useState(true)
  const [page, setPage] = useState(window.location.hash.replace('#', '') || 'dashboard')
  const [dashboardIndicators, setDashboardIndicators] = useState(indicators.map((item) => ({ ...item, value: '0' })))
  const [dashboardLoading, setDashboardLoading] = useState(true)
  const [dashboardError, setDashboardError] = useState('')

  useEffect(() => {
    const handleHashChange = () => setPage(window.location.hash.replace('#', '') || 'dashboard')
    window.addEventListener('hashchange', handleHashChange)
    return () => window.removeEventListener('hashchange', handleHashChange)
  }, [])

  useEffect(() => {
    currentUser().then(setUser).catch(() => setUser(null)).finally(() => setAuthLoading(false))
  }, [])

  useEffect(() => { if (page !== 'dashboard' || !user) return; apiGet<any>('/dashboard/resumen').then((data) => setDashboardIndicators([
    { ...indicators[0], value: String(data.aprendices) }, { ...indicators[1], value: String(data.juicios) },
    { ...indicators[2], value: String(data.aprobados) }, { ...indicators[3], value: String(data.pendientes) },
  ])).catch((reason) => setDashboardError(reason instanceof Error ? reason.message : 'No fue posible cargar el dashboard.')).finally(() => setDashboardLoading(false)) }, [page, user])

  async function signOut() {
    try { await logout() } finally { setUser(null) }
  }

  if (authLoading) return <main className="login-page"><p className="auth-loading">Validando sesión…</p></main>
  if (!user) return <Login onAuthenticated={setUser} />

  const initials = user.nombre.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()

  return (
    <div className="dashboard-layout">
      <div className="app-promo">
        <span>✦</span>
        <strong>Convierte los datos académicos en decisiones oportunas</strong>
        <a href="#analitica">Ver analítica</a>
      </div>
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">JE</div>
          <div>
            <strong>Juicios</strong>
            <span>Evaluativos</span>
          </div>
        </div>

        <nav className="main-nav" aria-label="Navegación principal">
          <a className={`nav-item ${page === 'dashboard' ? 'active' : ''}`} href="#dashboard"><span>▦</span> Dashboard</a>
          <a className={`nav-item ${page === 'aprendices' ? 'active' : ''}`} href="#aprendices"><span>♙</span> Aprendices</a>
          <a className={`nav-item ${page === 'juicios' ? 'active' : ''}`} href="#juicios"><span>✓</span> Juicios evaluativos</a>
          <a className={`nav-item ${page === 'analitica' ? 'active' : ''}`} href="#analitica"><span>◉</span> Analítica avanzada</a>
          <details className="more-nav">
            <summary>Gestión <span>⌄</span></summary>
            <div className="more-nav-menu">
              <a className={`nav-item ${page === 'programas' ? 'active' : ''}`} href="#programas"><span>▤</span> Programas y fichas</a>
              <a className={`nav-item ${page === 'competencias' ? 'active' : ''}`} href="#competencias"><span>◇</span> Competencias</a>
              <a className={`nav-item ${page.startsWith('resultados') ? 'active' : ''}`} href="#resultados"><span>R</span> Resultados de aprendizaje</a>
              <a className={`nav-item ${page === 'fases' ? 'active' : ''}`} href="#fases"><span>⌗</span> Fases y actividades</a>
              <a className={`nav-item ${page === 'dashboard-fases' ? 'active' : ''}`} href="#dashboard-fases"><span>◫</span> Dashboard de fases</a>
              <a className={`nav-item ${page === 'importaciones' ? 'active' : ''}`} href="#importaciones"><span>↑</span> Importaciones</a>
            </div>
          </details>
        </nav>

        <div className="sidebar-footer">
          <div className="user-avatar">{initials}</div>
          <div className="user-info"><strong>{user.nombre}</strong><span>{user.rol}</span></div>
          <button className="logout-button" onClick={signOut} title="Cerrar sesión" aria-label="Cerrar sesión">↪</button>
        </div>
      </aside>

      <main className="dashboard-main" id="dashboard">
        {page.startsWith('aprendiz/') ? <AprendizDetalle id={Number(page.split('/')[1]) || 1} /> : page === 'aprendices' ? <Aprendices /> : page === 'juicios' ? <JuiciosEvaluativos /> : page === 'importaciones' ? <Importaciones /> : page === 'programas' ? <ProgramasFichas /> : page === 'competencias' ? <Competencias /> : page.startsWith('resultados') ? <ResultadosAprendizaje competenceCode={page.split('/')[1]} /> : page === 'fases' ? <FasesActividades /> : page === 'dashboard-fases' ? <DashboardFases /> : page === 'analitica' ? <Suspense fallback={<div className="content-wrapper"><p>Cargando analítica…</p></div>}><AnaliticaAvanzada /></Suspense> : <div className="content-wrapper dashboard-content-wrapper">
          <AsyncNotice loading={dashboardLoading} error={dashboardError} />
          <section className="page-heading">
            <div><p className="eyebrow">Resumen general</p><h1>👋 Hola, {user.nombre.split(' ')[0]}</h1><p className="subtitle">Aquí tienes el panorama académico de tus aprendices.</p></div>
            <div className="heading-actions"><button className="outline-button">Últimos 30 días⌄</button><button className="primary-button">＋ Importar reporte</button></div>
          </section>

          <section className="indicator-grid">
            {dashboardIndicators.map((indicator) => <article className="indicator-card" key={indicator.label}>
              <div className={`indicator-icon ${indicator.tone}`}>{indicator.icon}</div>
              <div><p>{indicator.label}</p><h2>{indicator.value}</h2>{indicator.detail && <small>{indicator.detail}</small>}</div>
              <span className="trend">↗</span>
            </article>)}
          </section>

          <DashboardDetailedCharts />

          <section className="dashboard-grid top-charts">
            <article className="panel progress-panel">
              <div className="panel-heading"><div><h3>Avance general</h3><p>Distribución de juicios evaluativos</p></div><button className="more-button">•••</button></div>
              <div className="progress-content"><div className="donut"><div><strong>76,4%</strong><span>Aprobación</span></div></div><div className="legend"><div><i className="dot approved" /><span>Aprobados</span><strong>2.174</strong></div><div><i className="dot pending" /><span>Pendientes</span><strong>672</strong></div><div><i className="dot not-evaluated" /><span>Sin registrar</span><strong>86</strong></div></div></div>
            </article>
            <article className="panel bar-panel">
              <div className="panel-heading"><div><h3>Juicios por estado</h3><p>Comparativo de los últimos meses</p></div><button className="more-button">•••</button></div>
              <div className="bar-chart"><div className="y-axis"><span>800</span><span>600</span><span>400</span><span>200</span><span>0</span></div><div className="bars-area"><div className="grid-line" /><div className="grid-line" /><div className="grid-line" /><div className="grid-line" /><div className="bar-group"><div className="bar approved-bar" style={{ height: '68%' }} /><div className="bar pending-bar" style={{ height: '27%' }} /><small>Mar</small></div><div className="bar-group"><div className="bar approved-bar" style={{ height: '78%' }} /><div className="bar pending-bar" style={{ height: '35%' }} /><small>Abr</small></div><div className="bar-group"><div className="bar approved-bar" style={{ height: '86%' }} /><div className="bar pending-bar" style={{ height: '29%' }} /><small>May</small></div><div className="bar-group"><div className="bar approved-bar" style={{ height: '92%' }} /><div className="bar pending-bar" style={{ height: '25%' }} /><small>Jun</small></div></div></div><div className="chart-legend"><span><i className="dot approved" /> Aprobados</span><span><i className="dot pending" /> Pendientes</span></div>
            </article>
          </section>

          <section className="dashboard-grid bottom-grid">
            <article className="panel competence-panel"><div className="panel-heading"><div><h3>Aprobación por competencia</h3><p>Porcentaje de cumplimiento</p></div><button className="more-button">•••</button></div><div className="competence-list">{competencies.map((item) => <div className="competence-row" key={item.name}><div className="competence-label"><span>{item.name}</span><strong>{item.value}%</strong></div><div className="track"><span style={{ width: `${item.value}%` }} /></div></div>)}</div></article>
            <article className="panel attention-panel"><div className="panel-heading"><div><h3>Requieren atención</h3><p>Aprendices con menor avance</p></div><a href="#aprendices" className="view-all">Ver todos</a></div><div className="attention-list">{learners.slice(2).map((learner) => <div className="attention-row" key={learner.document}><div className="small-avatar">{learner.initials}</div><div className="learner-name"><strong>{learner.name}</strong><span>{learner.pending} juicios pendientes</span></div><strong className="low-progress">{learner.progress}%</strong></div>)}</div></article>
          </section>

          <section className="panel learners-panel"><div className="panel-heading"><div><h3>Resumen de aprendices</h3><p>Vista rápida del avance individual</p></div><a href="#aprendices" className="view-all">Ver listado completo →</a></div><div className="table-wrap"><table><thead><tr><th>Aprendiz</th><th>Documento</th><th>Aprobados</th><th>Pendientes</th><th>Avance</th><th /></tr></thead><tbody>{learners.map((learner) => <tr key={learner.document}><td><div className="table-person"><div className="small-avatar">{learner.initials}</div><strong>{learner.name}</strong></div></td><td>{learner.document}</td><td><span className="number-approved">{learner.approved}</span></td><td><span className="number-pending">{learner.pending}</span></td><td><div className="table-progress"><span>{learner.progress}%</span><div className="track"><span style={{ width: `${learner.progress}%` }} /></div></div></td><td><button className="row-action">→</button></td></tr>)}</tbody></table></div></section>
        </div>}
      </main>
    </div>
  )
}

export default App
