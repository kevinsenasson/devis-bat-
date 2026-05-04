import { create } from 'zustand'
import type { AuthUser } from '../../types/api'

type AuthStatus = 'booting' | 'authenticated' | 'guest'

type AuthState = {
  user: AuthUser | null
  status: AuthStatus
  sessionMessage: string | null
  setAuthenticated: (user: AuthUser) => void
  setGuest: (message?: string | null) => void
  clearMessage: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  status: 'booting',
  sessionMessage: null,
  setAuthenticated: (user) =>
    set({
      user,
      status: 'authenticated',
      sessionMessage: null,
    }),
  setGuest: (message) =>
    set({
      user: null,
      status: 'guest',
      sessionMessage: message ?? null,
    }),
  clearMessage: () => set({ sessionMessage: null }),
}))