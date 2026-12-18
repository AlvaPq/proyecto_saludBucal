import { createContext, useContext } from 'react'

export const ApiSesion = createContext(null)

export function useApi() {
  return useContext(ApiSesion)
}

export async function leerRespuesta(respuesta, mensaje) {
  if (respuesta.ok) return respuesta.status === 204 ? null : respuesta.json()

  const datos = await respuesta.json().catch(() => null)
  const detalles = Object.values(datos?.detalles ?? {}).join(' ')
  throw new Error(detalles || datos?.mensaje || datos?.detail || mensaje)
}
