import { createContext, useContext } from 'react'

export const ApiSesion = createContext(null)

export function useApi() {
  return useContext(ApiSesion)
}
