const trimSlash = (value: string) => value.replace(/\/$/, '')

export const env = {
  apiBaseUrl: trimSlash(import.meta.env.VITE_API_URL ?? 'http://localhost:8081'),
  appName: import.meta.env.VITE_APP_NAME ?? 'BTP Facture',
}