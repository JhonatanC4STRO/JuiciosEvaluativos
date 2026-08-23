export type AprendizApi = {
  id: number
  documento: string
  nombre: string
  ficha: string
  estado: string
  aprobados: number
  pendientes: number
  avance: number
}

import { apiGet } from './api'

export async function obtenerAprendices(search = ''): Promise<AprendizApi[]> {
  return apiGet<AprendizApi[]>(`/aprendices?search=${encodeURIComponent(search)}`)
}
