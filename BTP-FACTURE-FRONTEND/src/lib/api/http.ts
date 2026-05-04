import axios from 'axios'
import { env } from '../env'
import { useAuthStore } from '../../app/store/auth-store'
import type { ApiResponse, AuthUser } from '../../types/api'

declare module 'axios' {
  export interface InternalAxiosRequestConfig {
    _retry?: boolean
  }
}

const refreshClient = axios.create({
  baseURL: env.apiBaseUrl,
  withCredentials: true,
})

export const http = axios.create({
  baseURL: env.apiBaseUrl,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
})

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config

    if (
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retry &&
      !String(originalRequest.url ?? '').includes('/api/auth/refresh')
    ) {
      originalRequest._retry = true

      try {
        const refreshResponse = await refreshClient.post<ApiResponse<AuthUser>>('/api/auth/refresh')
        const user = refreshResponse.data.data

        if (user) {
          useAuthStore.getState().setAuthenticated(user)
        }

        return http(originalRequest)
      } catch {
        useAuthStore.getState().setGuest('Votre session a expiré. Merci de vous reconnecter.')
      }
    }

    return Promise.reject(error)
  },
)