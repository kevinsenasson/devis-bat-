export const formatCurrency = (value?: number | string | null) => {
  if (value === undefined || value === null || value === '') {
    return '0,00 €'
  }

  return new Intl.NumberFormat('fr-FR', {
    style: 'currency',
    currency: 'EUR',
  }).format(Number(value))
}

export const formatDate = (value?: string | null) => {
  if (!value) {
    return 'Non renseigné'
  }

  return new Intl.DateTimeFormat('fr-FR', {
    dateStyle: 'medium',
  }).format(new Date(value))
}

export const sentenceCase = (value: string) =>
  value
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/(^|\s)\S/g, (character) => character.toUpperCase())

export const toNumber = (value: string | number | undefined | null) => {
  if (typeof value === 'number') {
    return value
  }

  if (!value) {
    return 0
  }

  return Number(String(value).replace(',', '.'))
}