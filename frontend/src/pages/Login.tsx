import { FormEvent, useState } from 'react'
import { AuthUser, login } from '../services/api'

export default function Login({ onAuthenticated }: { onAuthenticated: (user: AuthUser) => void }) {
  const [email, setEmail] = useState('admin@juicios.local')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function submit(event: FormEvent) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      onAuthenticated(await login(email, password))
    } catch {
      setError('El correo o la contraseña no son correctos.')
    } finally {
      setSubmitting(false)
    }
  }

  return <main className="login-page">
    <section className="login-card">
      <div className="login-brand"><div className="brand-mark">JE</div><div><strong>Juicios</strong><span>Evaluativos</span></div></div>
      <p className="eyebrow">Acceso administrativo</p>
      <h1>Iniciar sesión</h1>
      <p className="login-subtitle">Ingresa tus credenciales para consultar y gestionar la información académica.</p>
      <form onSubmit={submit}>
        <label>Correo electrónico<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="username" required /></label>
        <label>Contraseña<input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" required /></label>
        {error && <p className="login-error" role="alert">{error}</p>}
        <button className="primary-button login-submit" disabled={submitting}>{submitting ? 'Ingresando…' : 'Ingresar'}</button>
      </form>
      <small className="development-access">Acceso inicial de desarrollo. Cambia estas credenciales antes de publicar.</small>
    </section>
  </main>
}
