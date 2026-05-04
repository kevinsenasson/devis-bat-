export type TypeClient = 'PARTICULIER' | 'PROFESSIONNEL'

export type ChantierStatut = 'EN_PREPARATION' | 'EN_COURS' | 'TERMINE' | 'ANNULE'

export type DevisStatut = 'BROUILLON' | 'ENVOYE' | 'ACCEPTE' | 'REFUSE' | 'EXPIRE'

export type FactureStatut = 'BROUILLON' | 'EMISE' | 'PARTIELLEMENT_PAYEE' | 'PAYEE' | 'EN_RETARD' | 'ANNULEE'

export type FactureType = 'CLASSIQUE' | 'ACOMPTE' | 'SITUATION' | 'SOLDE'

export type ModePaiement = 'VIREMENT' | 'CHEQUE' | 'ESPECES' | 'CARTE' | 'AUTRE'

export type Client = {
  id: number
  typeClient: TypeClient
  prenom?: string | null
  nom?: string | null
  raisonSociale?: string | null
  siret?: string | null
  adresse?: string | null
  ville?: string | null
  codePostal?: string | null
  telephone?: string | null
  email?: string | null
  notes?: string | null
  actif: boolean
  nomComplet: string
  createdAt: string
  updatedAt: string
}

export type ClientPayload = {
  typeClient: TypeClient
  prenom?: string
  nom?: string
  raisonSociale?: string
  siret?: string
  adresse?: string
  ville?: string
  codePostal?: string
  telephone?: string
  email?: string
  notes?: string
}

export type Chantier = {
  id: number
  clientId: number
  clientNomComplet: string
  reference?: string | null
  libelle: string
  adresseChantier?: string | null
  villeChantier?: string | null
  codePostalChantier?: string | null
  dateDebut?: string | null
  dateFinPrevue?: string | null
  dateFinReelle?: string | null
  statut: ChantierStatut
  notes?: string | null
  createdAt: string
  updatedAt: string
}

export type ChantierPayload = {
  clientId: number
  reference?: string
  libelle: string
  adresseChantier?: string
  villeChantier?: string
  codePostalChantier?: string
  dateDebut?: string
  dateFinPrevue?: string
  statut?: ChantierStatut
  notes?: string
}

export type Article = {
  id: number
  reference?: string | null
  designation: string
  description?: string | null
  unite: string
  prixUnitaireHt: number | string
  tauxTva: number | string
  categorie?: string | null
  actif: boolean
  createdAt: string
  updatedAt: string
}

export type ArticlePayload = {
  reference?: string
  designation: string
  description?: string
  unite: string
  prixUnitaireHt: number
  tauxTva: number
  categorie?: string
}

export type LignePayload = {
  lot?: string
  ordre?: number
  designation: string
  description?: string
  unite?: string
  quantite: number
  prixUnitaireHt: number
  tauxTva: number
  remiseLignePourcent?: number
}

export type DevisLigne = LignePayload & {
  id: number
  montantHt: number | string
  montantTva: number | string
  montantTtc: number | string
}

export type Devis = {
  id: number
  chantierId: number
  chantierLibelle: string
  clientNomComplet: string
  numero: string
  objet?: string | null
  dateEmission: string
  dateValidite?: string | null
  statut: DevisStatut
  notes?: string | null
  conditionsPaiement?: string | null
  remiseGlobalePourcent?: number | string | null
  totalHt: number | string
  totalTva: number | string
  totalTtc: number | string
  pdfUrl?: string | null
  dateSignature?: string | null
  lignes: DevisLigne[]
  createdAt: string
  updatedAt: string
}

export type DevisPayload = {
  chantierId: number
  objet?: string
  dateEmission: string
  dateValidite?: string
  notes?: string
  conditionsPaiement?: string
  remiseGlobalePourcent?: number
  lignes: LignePayload[]
}

export type Paiement = {
  id: number
  factureId: number
  factureNumero: string
  datePaiement: string
  montant: number | string
  modePaiement: ModePaiement
  reference?: string | null
  notes?: string | null
  createdAt: string
}

export type PaiementPayload = {
  datePaiement: string
  montant: number
  modePaiement: ModePaiement
  reference?: string
  notes?: string
}

export type FactureLigne = LignePayload & {
  id: number
  montantHt: number | string
  montantTva: number | string
  montantTtc: number | string
}

export type Facture = {
  id: number
  devisId?: number | null
  devisNumero?: string | null
  chantierId?: number | null
  chantierLibelle?: string | null
  clientNomComplet?: string | null
  numero: string
  typeFacture?: FactureType | null
  pourcentageAcompte?: number | string | null
  dateEmission: string
  dateEcheance?: string | null
  statut: FactureStatut
  notes?: string | null
  conditionsPaiement?: string | null
  totalHt: number | string
  totalTva: number | string
  totalTtc: number | string
  montantDejaRegle: number | string
  soldeRestant: number | string
  pdfUrl?: string | null
  lignes: FactureLigne[]
  paiements: Paiement[]
  createdAt: string
  updatedAt: string
}

export type FacturePayload = {
  devisId?: number
  chantierId?: number
  typeFacture?: FactureType
  pourcentageAcompte?: number
  dateEmission: string
  dateEcheance?: string
  notes?: string
  conditionsPaiement?: string
  lignes?: LignePayload[]
}