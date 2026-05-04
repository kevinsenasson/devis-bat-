import { http } from './http'
import type { ApiResponse, AuthUser } from '../../types/api'

export type LoginPayload = {
  email: string
  password: string
}

export type RegisterPayload = {
  prenom: string
  nom: string
  email: string
  password: string
  nomEntreprise: string
  siret?: string
  codePostal?: string
  ville?: string
}

const unwrap = <T>(response: ApiResponse<T>) => {
  if (!response.success) {
    throw new Error(response.message ?? 'Une erreur est survenue.')
  }

  return response.data as T
}

export const authApi = {
  login: async (payload: LoginPayload) => {
    const { data } = await http.post<ApiResponse<AuthUser>>('/api/auth/login', payload)
    return unwrap(data)
  },
  register: async (payload: RegisterPayload) => {
    const { data } = await http.post<ApiResponse<AuthUser>>('/api/auth/register', payload)
    return unwrap(data)
  },
  refresh: async () => {
    const { data } = await http.post<ApiResponse<AuthUser>>('/api/auth/refresh')
    return unwrap(data)
  },
  logout: async () => {
    const { data } = await http.post<ApiResponse<null>>('/api/auth/logout')
    return data
  },
}