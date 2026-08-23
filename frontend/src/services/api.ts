const API_URL = import.meta.env.VITE_API_URL || '/api'

export type AuthUser = { id: number; nombre: string; email: string; rol: string }

async function errorMessage(response: Response, fallback: string) {
  if (response.status === 401) return 'La sesión no es válida.'
  if (response.status === 403) return 'No tienes permiso para realizar esta acción.'
  return fallback
}

export async function apiGet<T>(path: string): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, { credentials: 'include' })
  if (!response.ok) throw new Error(await errorMessage(response, `No fue posible consultar ${path}`))
  return response.json()
}

export async function apiPost<T>(path: string, body: unknown): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body),
    credentials: 'include',
  })
  if (!response.ok) throw new Error(await errorMessage(response, 'No fue posible guardar la información'))
  return response.json()
}

export async function apiDelete(path: string): Promise<void> {
  const response = await fetch(`${API_URL}${path}`, { method: 'DELETE', credentials: 'include' })
  if (!response.ok) throw new Error(await errorMessage(response, 'No fue posible eliminar la información'))
}

export async function previewImport(file: File, type: 'APRENDICES' | 'JUICIOS') {
  const form = new FormData()
  form.append('archivo', file)
  const response = await fetch(`${API_URL}/importaciones/preview?tipo=${type}`, { method: 'POST', body: form, credentials: 'include' })
  if (!response.ok) throw new Error(await errorMessage(response, 'No fue posible validar el archivo'))
  return response.json()
}

export async function importFile(file: File, type: 'APRENDICES' | 'JUICIOS') {
  const form = new FormData()
  form.append('archivo', file)
  const response = await fetch(`${API_URL}/importaciones?tipo=${type}`, { method: 'POST', body: form, credentials: 'include' })
  if (!response.ok) throw new Error(await errorMessage(response, 'No fue posible importar el archivo'))
  return response.json()
}

export async function login(email: string, password: string): Promise<AuthUser> {
  return apiPost<AuthUser>('/auth/login', { email, password })
}

export async function currentUser(): Promise<AuthUser | null> {
  const response = await fetch(`${API_URL}/auth/me`, { credentials: 'include' })
  if (response.status === 401) return null
  if (!response.ok) throw new Error('No fue posible validar la sesión.')
  return response.json()
}

export async function logout(): Promise<void> {
  const response = await fetch(`${API_URL}/auth/logout`, { method: 'POST', credentials: 'include' })
  if (!response.ok && response.status !== 401) throw new Error('No fue posible cerrar la sesión.')
}
