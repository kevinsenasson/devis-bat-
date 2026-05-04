import type { ApiResponse, PageResponse } from '../../types/api'

export const unwrapResponse = <T>(response: ApiResponse<T>) => {
  if (!response.success) {
    throw new Error(response.message ?? 'Une erreur est survenue.')
  }

  return response.data as T
}

export const buildPageParams = (page: number, size = 10, extras?: Record<string, string | number | undefined>) => {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  })

  Object.entries(extras ?? {}).forEach(([key, value]) => {
    if (value !== undefined && value !== '') {
      params.set(key, String(value))
    }
  })

  return params
}

export type PaginatedResult<T> = PageResponse<T>