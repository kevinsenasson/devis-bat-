import { http } from './http'
import { buildPageParams, unwrapResponse } from './core'
import type { ApiResponse, PageResponse } from '../../types/api'
import type {
  Article,
  ArticlePayload,
  Chantier,
  ChantierPayload,
  ChantierStatut,
  Client,
  ClientPayload,
  Devis,
  DevisPayload,
  DevisStatut,
  Facture,
  FacturePayload,
  Paiement,
  PaiementPayload,
} from '../../types/business'

export const clientsApi = {
  list: async (page: number, search = '') => {
    const { data } = await http.get<ApiResponse<PageResponse<Client>>>(`/api/clients?${buildPageParams(page, 10, { search })}`)
    return unwrapResponse(data)
  },
  create: async (payload: ClientPayload) => {
    const { data } = await http.post<ApiResponse<Client>>('/api/clients', payload)
    return unwrapResponse(data)
  },
}

export const chantiersApi = {
  list: async (page: number, statut?: ChantierStatut | '') => {
    const { data } = await http.get<ApiResponse<PageResponse<Chantier>>>(`/api/chantiers?${buildPageParams(page, 10, { statut })}`)
    return unwrapResponse(data)
  },
  create: async (payload: ChantierPayload) => {
    const { data } = await http.post<ApiResponse<Chantier>>('/api/chantiers', payload)
    return unwrapResponse(data)
  },
  updateStatus: async (id: number, statut: ChantierStatut) => {
    const { data } = await http.patch<ApiResponse<null>>(`/api/chantiers/${id}/statut?statut=${statut}`)
    return data
  },
}

export const articlesApi = {
  list: async (page: number, search = '') => {
    const { data } = await http.get<ApiResponse<PageResponse<Article>>>(`/api/articles?${buildPageParams(page, 10, { search })}`)
    return unwrapResponse(data)
  },
  create: async (payload: ArticlePayload) => {
    const { data } = await http.post<ApiResponse<Article>>('/api/articles', payload)
    return unwrapResponse(data)
  },
}

export const devisApi = {
  list: async (page: number) => {
    const { data } = await http.get<ApiResponse<PageResponse<Devis>>>(`/api/devis?${buildPageParams(page)}`)
    return unwrapResponse(data)
  },
  detail: async (id: number) => {
    const { data } = await http.get<ApiResponse<Devis>>(`/api/devis/${id}`)
    return unwrapResponse(data)
  },
  create: async (payload: DevisPayload) => {
    const { data } = await http.post<ApiResponse<Devis>>('/api/devis', payload)
    return unwrapResponse(data)
  },
  updateStatus: async (id: number, statut: DevisStatut) => {
    const { data } = await http.patch<ApiResponse<Devis>>(`/api/devis/${id}/statut?statut=${statut}`)
    return unwrapResponse(data)
  },
}

export const facturesApi = {
  list: async (page: number) => {
    const { data } = await http.get<ApiResponse<PageResponse<Facture>>>(`/api/factures?${buildPageParams(page)}`)
    return unwrapResponse(data)
  },
  detail: async (id: number) => {
    const { data } = await http.get<ApiResponse<Facture>>(`/api/factures/${id}`)
    return unwrapResponse(data)
  },
  create: async (payload: FacturePayload) => {
    const { data } = await http.post<ApiResponse<Facture>>('/api/factures', payload)
    return unwrapResponse(data)
  },
  emettre: async (id: number) => {
    const { data } = await http.post<ApiResponse<Facture>>(`/api/factures/${id}/emettre`)
    return unwrapResponse(data)
  },
  paiements: async (id: number) => {
    const { data } = await http.get<ApiResponse<Paiement[]>>(`/api/factures/${id}/paiements`)
    return unwrapResponse(data)
  },
  enregistrerPaiement: async (id: number, payload: PaiementPayload) => {
    const { data } = await http.post<ApiResponse<Paiement>>(`/api/factures/${id}/paiements`, payload)
    return unwrapResponse(data)
  },
}