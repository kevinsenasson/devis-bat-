export type ApiResponse<T> = {
  success: boolean
  message?: string | null
  data?: T | null
  timestamp: string
}

export type PageResponse<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}

export type AuthUser = {
  userId: number
  email: string
  prenom: string
  nom: string
  role: string
  tenantId?: number | null
  tenantNom?: string | null
  setupComplete: boolean
}