import { useEffect, useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { chantiersApi, facturesApi } from '../../../lib/api/resources'
import type { FacturePayload, FactureType, ModePaiement } from '../../../types/business'
import { formatCurrency, formatDate, sentenceCase, toNumber } from '../../../lib/utils/format'
import { MetricCard } from '../../../components/ui/MetricCard'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'

const factureSchema = z.object({
  chantierId: z.string().min(1, 'Le chantier est obligatoire'),
  typeFacture: z.enum(['CLASSIQUE', 'ACOMPTE', 'SITUATION', 'SOLDE']).optional(),
  dateEmission: z.string().min(1, 'La date d\'émission est obligatoire'),
  dateEcheance: z.string().optional(),
  notes: z.string().optional(),
  conditionsPaiement: z.string().optional(),
  designation: z.string().min(1, 'La désignation est obligatoire'),
  description: z.string().optional(),
  unite: z.string().optional(),
  quantite: z.string().min(1, 'La quantité est obligatoire'),
  prixUnitaireHt: z.string().min(1, 'Le prix unitaire est obligatoire'),
  tauxTva: z.string().min(1, 'Le taux de TVA est obligatoire'),
})

const paiementSchema = z.object({
  datePaiement: z.string().min(1, 'La date de paiement est obligatoire'),
  montant: z.string().min(1, 'Le montant est obligatoire'),
  modePaiement: z.enum(['VIREMENT', 'CHEQUE', 'ESPECES', 'CARTE', 'AUTRE']),
  reference: z.string().max(100).optional(),
  notes: z.string().optional(),
})

type FactureFormValues = z.infer<typeof factureSchema>
type PaiementFormValues = z.infer<typeof paiementSchema>

export function FacturesPage() {
  const queryClient = useQueryClient()
  const [page] = useState(0)
  const [selectedId, setSelectedId] = useState<number | null>(null)

  const factureForm = useForm<FactureFormValues>({
    resolver: zodResolver(factureSchema),
    defaultValues: {
      chantierId: '',
      typeFacture: 'CLASSIQUE',
      dateEmission: new Date().toISOString().slice(0, 10),
      dateEcheance: '',
      notes: '',
      conditionsPaiement: 'Paiement à 30 jours fin de mois',
      designation: '',
      description: '',
      unite: 'u',
      quantite: '1',
      prixUnitaireHt: '',
      tauxTva: '20',
    },
  })

  const paiementForm = useForm<PaiementFormValues>({
    resolver: zodResolver(paiementSchema),
    defaultValues: {
      datePaiement: new Date().toISOString().slice(0, 10),
      montant: '',
      modePaiement: 'VIREMENT',
      reference: '',
      notes: '',
    },
  })

  const facturesListQuery = useQuery({
    queryKey: ['factures', page],
    queryFn: () => facturesApi.list(page),
  })
  const chantiersQuery = useQuery({
    queryKey: ['chantiers', 'options-facture'],
    queryFn: () => chantiersApi.list(0),
  })
  const selectedFactureQuery = useQuery({
    queryKey: ['factures', 'detail', selectedId],
    queryFn: () => facturesApi.detail(selectedId as number),
    enabled: selectedId !== null,
  })

  useEffect(() => {
    if (!selectedId && facturesListQuery.data?.content?.length) {
      setSelectedId(facturesListQuery.data.content[0].id)
    }
  }, [facturesListQuery.data, selectedId])

  const createMutation = useMutation({
    mutationFn: (payload: FacturePayload) => facturesApi.create(payload),
    onSuccess: (facture) => {
      setSelectedId(facture.id)
      queryClient.invalidateQueries({ queryKey: ['factures'] })
    },
  })

  const emettreMutation = useMutation({
    mutationFn: (id: number) => facturesApi.emettre(id),
    onSuccess: (facture) => {
      setSelectedId(facture.id)
      queryClient.invalidateQueries({ queryKey: ['factures'] })
      queryClient.invalidateQueries({ queryKey: ['factures', 'detail', facture.id] })
    },
  })

  const paiementMutation = useMutation({
    mutationFn: ({ id, values }: { id: number; values: PaiementFormValues }) =>
      facturesApi.enregistrerPaiement(id, {
        datePaiement: values.datePaiement,
        montant: toNumber(values.montant),
        modePaiement: values.modePaiement as ModePaiement,
        reference: values.reference,
        notes: values.notes,
      }),
    onSuccess: (_, variables) => {
      paiementForm.reset({
        datePaiement: new Date().toISOString().slice(0, 10),
        montant: '',
        modePaiement: 'VIREMENT',
        reference: '',
        notes: '',
      })
      queryClient.invalidateQueries({ queryKey: ['factures', 'detail', variables.id] })
      queryClient.invalidateQueries({ queryKey: ['factures'] })
    },
  })

  const stats = useMemo(() => {
    const rows = facturesListQuery.data?.content ?? []
    return {
      total: facturesListQuery.data?.totalElements ?? 0,
      payees: rows.filter((row) => row.statut === 'PAYEE').length,
      encours: rows.reduce((sum, row) => sum + Number(row.soldeRestant), 0),
    }
  }, [facturesListQuery.data])

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro kicker="Facturation" title="Factures & paiements" description="Émettez, suivez, puis encaissez vos documents sans sortir du même espace." />

      <div className="row g-4">
        <div className="col-lg-4"><MetricCard label="Factures" value={String(stats.total)} tone="warm" /></div>
        <div className="col-lg-4"><MetricCard label="Payées visibles" value={String(stats.payees)} tone="cool" /></div>
        <div className="col-lg-4"><MetricCard label="Solde restant" value={formatCurrency(stats.encours)} /></div>
      </div>

      <div className="row g-4 align-items-start">
        <div className="col-xl-5 d-flex flex-column gap-4">
          <ResourcePanel title="Liste des factures" subtitle="Vue synthétique des encaissements et des statuts.">
            <div className="list-group list-group-flush">
              {(facturesListQuery.data?.content ?? []).map((facture) => (
                <button key={facture.id} type="button" className={`list-group-item list-group-item-action border rounded-4 mb-2 ${selectedId === facture.id ? 'active' : ''}`} onClick={() => setSelectedId(facture.id)}>
                  <div className="d-flex justify-content-between align-items-start gap-3">
                    <div>
                      <div className="fw-bold">{facture.numero}</div>
                      <div className="small opacity-75">{facture.clientNomComplet}</div>
                    </div>
                    <span className={`badge ${selectedId === facture.id ? 'text-bg-light' : 'text-bg-light border'}`}>{sentenceCase(facture.statut)}</span>
                  </div>
                  <div className="small mt-2 opacity-75">{facture.chantierLibelle || 'Sans chantier affiché'}</div>
                  <div className="small mt-2 fw-semibold">{formatCurrency(facture.totalTtc)}</div>
                </button>
              ))}
            </div>
          </ResourcePanel>

          <ResourcePanel title="Créer une facture" subtitle="Version initiale avec une ligne manuelle et choix du type.">
            {createMutation.isError ? <div className="alert alert-danger">{(createMutation.error as Error).message}</div> : null}
            <form className="d-grid gap-3" onSubmit={factureForm.handleSubmit((values) => createMutation.mutate({
              chantierId: Number(values.chantierId),
              typeFacture: values.typeFacture as FactureType,
              dateEmission: values.dateEmission,
              dateEcheance: values.dateEcheance,
              notes: values.notes,
              conditionsPaiement: values.conditionsPaiement,
              lignes: [{
                designation: values.designation,
                description: values.description,
                unite: values.unite,
                quantite: toNumber(values.quantite),
                prixUnitaireHt: toNumber(values.prixUnitaireHt),
                tauxTva: toNumber(values.tauxTva),
              }],
            }))}>
              <div>
                <label className="form-label fw-semibold">Chantier</label>
                <select className="form-select" {...factureForm.register('chantierId')}>
                  <option value="">Choisir un chantier</option>
                  {(chantiersQuery.data?.content ?? []).map((chantier) => (
                    <option key={chantier.id} value={chantier.id}>{chantier.libelle}</option>
                  ))}
                </select>
                <div className="text-danger small mt-1">{factureForm.formState.errors.chantierId?.message}</div>
              </div>
              <div>
                <label className="form-label fw-semibold">Type de facture</label>
                <select className="form-select" {...factureForm.register('typeFacture')}>
                  <option value="CLASSIQUE">Classique</option>
                  <option value="ACOMPTE">Acompte</option>
                  <option value="SITUATION">Situation</option>
                  <option value="SOLDE">Solde</option>
                </select>
              </div>
              <div className="row g-3">
                <div className="col-md-6"><DateEntry label="Date émission" registration={factureForm.register('dateEmission')} error={factureForm.formState.errors.dateEmission?.message} /></div>
                <div className="col-md-6"><DateEntry label="Date échéance" registration={factureForm.register('dateEcheance')} error={factureForm.formState.errors.dateEcheance?.message} /></div>
              </div>
              <InputEntry label="Conditions de paiement" registration={factureForm.register('conditionsPaiement')} error={factureForm.formState.errors.conditionsPaiement?.message} />
              <InputEntry label="Désignation" registration={factureForm.register('designation')} error={factureForm.formState.errors.designation?.message} />
              <InputEntry label="Description" registration={factureForm.register('description')} error={factureForm.formState.errors.description?.message} />
              <div className="row g-3">
                <div className="col-md-3"><InputEntry label="Unité" registration={factureForm.register('unite')} error={factureForm.formState.errors.unite?.message} /></div>
                <div className="col-md-3"><InputEntry label="Quantité" registration={factureForm.register('quantite')} error={factureForm.formState.errors.quantite?.message} /></div>
                <div className="col-md-3"><InputEntry label="Prix HT" registration={factureForm.register('prixUnitaireHt')} error={factureForm.formState.errors.prixUnitaireHt?.message} /></div>
                <div className="col-md-3"><InputEntry label="TVA" registration={factureForm.register('tauxTva')} error={factureForm.formState.errors.tauxTva?.message} /></div>
              </div>
              <div>
                <label className="form-label fw-semibold">Notes</label>
                <textarea className="form-control" rows={3} {...factureForm.register('notes')} />
              </div>
              <button type="submit" className="btn-premium" disabled={createMutation.isPending}>{createMutation.isPending ? 'Création...' : 'Créer la facture'}</button>
            </form>
          </ResourcePanel>
        </div>

        <div className="col-xl-7 d-flex flex-column gap-4">
          <ResourcePanel title="Détail facture" subtitle="Vue de lecture et actions d'émission / paiement." actions={selectedFactureQuery.data ? <button type="button" className="btn btn-outline-secondary" disabled={emettreMutation.isPending} onClick={() => emettreMutation.mutate(selectedFactureQuery.data!.id)}>{emettreMutation.isPending ? 'Émission...' : 'Émettre la facture'}</button> : null}>
            {!selectedFactureQuery.data ? <div className="text-soft">Sélectionnez une facture pour afficher son détail.</div> : (
              <div className="d-flex flex-column gap-4">
                <div className="row g-3">
                  <div className="col-md-6"><FactDetail title="Numéro" value={selectedFactureQuery.data.numero} /></div>
                  <div className="col-md-6"><FactDetail title="Statut" value={sentenceCase(selectedFactureQuery.data.statut)} /></div>
                  <div className="col-md-6"><FactDetail title="Client" value={selectedFactureQuery.data.clientNomComplet || 'Non renseigné'} /></div>
                  <div className="col-md-6"><FactDetail title="Chantier" value={selectedFactureQuery.data.chantierLibelle || 'Non renseigné'} /></div>
                  <div className="col-md-6"><FactDetail title="Émission" value={formatDate(selectedFactureQuery.data.dateEmission)} /></div>
                  <div className="col-md-6"><FactDetail title="Échéance" value={formatDate(selectedFactureQuery.data.dateEcheance)} /></div>
                </div>
                <div className="row g-3">
                  <div className="col-md-3"><MetricCard label="HT" value={formatCurrency(selectedFactureQuery.data.totalHt)} /></div>
                  <div className="col-md-3"><MetricCard label="TVA" value={formatCurrency(selectedFactureQuery.data.totalTva)} tone="cool" /></div>
                  <div className="col-md-3"><MetricCard label="TTC" value={formatCurrency(selectedFactureQuery.data.totalTtc)} tone="warm" /></div>
                  <div className="col-md-3"><MetricCard label="Reste à encaisser" value={formatCurrency(selectedFactureQuery.data.soldeRestant)} tone="warm" /></div>
                </div>
                <div className="table-responsive">
                  <table className="table align-middle">
                    <thead>
                      <tr>
                        <th>Désignation</th>
                        <th>Qté</th>
                        <th>Prix HT</th>
                        <th>TTC</th>
                      </tr>
                    </thead>
                    <tbody>
                      {selectedFactureQuery.data.lignes.map((line) => (
                        <tr key={line.id}>
                          <td>
                            <div className="fw-semibold">{line.designation}</div>
                            <div className="small text-soft">{line.description || 'Sans description'}</div>
                          </td>
                          <td>{Number(line.quantite)}</td>
                          <td>{formatCurrency(line.prixUnitaireHt)}</td>
                          <td>{formatCurrency(line.montantTtc)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </ResourcePanel>

          <ResourcePanel title="Enregistrer un paiement" subtitle="Workflow d'encaissement complet sur la facture sélectionnée.">
            {paiementMutation.isError ? <div className="alert alert-danger">{(paiementMutation.error as Error).message}</div> : null}
            {!selectedFactureQuery.data ? <div className="text-soft">Sélectionnez une facture avant d'enregistrer un paiement.</div> : (
              <div className="row g-4 align-items-start">
                <div className="col-lg-6">
                  <form className="d-grid gap-3" onSubmit={paiementForm.handleSubmit((values) => paiementMutation.mutate({ id: selectedFactureQuery.data!.id, values }))}>
                    <DateEntry label="Date de paiement" registration={paiementForm.register('datePaiement')} error={paiementForm.formState.errors.datePaiement?.message} />
                    <InputEntry label="Montant" registration={paiementForm.register('montant')} error={paiementForm.formState.errors.montant?.message} />
                    <div>
                      <label className="form-label fw-semibold">Mode de paiement</label>
                      <select className="form-select" {...paiementForm.register('modePaiement')}>
                        {(['VIREMENT', 'CHEQUE', 'ESPECES', 'CARTE', 'AUTRE'] as ModePaiement[]).map((mode) => (
                          <option key={mode} value={mode}>{sentenceCase(mode)}</option>
                        ))}
                      </select>
                    </div>
                    <InputEntry label="Référence" registration={paiementForm.register('reference')} error={paiementForm.formState.errors.reference?.message} />
                    <div>
                      <label className="form-label fw-semibold">Notes</label>
                      <textarea className="form-control" rows={3} {...paiementForm.register('notes')} />
                    </div>
                    <button type="submit" className="btn-premium" disabled={paiementMutation.isPending}>{paiementMutation.isPending ? 'Enregistrement...' : 'Enregistrer le paiement'}</button>
                  </form>
                </div>
                <div className="col-lg-6">
                  <div className="rounded-4 border p-3 mb-3">
                    <div className="small text-uppercase fw-bold text-soft mb-2">Solde courant</div>
                    <div className="h3 fw-bold mb-0">{formatCurrency(selectedFactureQuery.data.soldeRestant)}</div>
                  </div>
                  <div className="list-group list-group-flush">
                    {selectedFactureQuery.data.paiements.length === 0 ? <div className="text-soft">Aucun paiement enregistré.</div> : selectedFactureQuery.data.paiements.map((paiement) => (
                      <div key={paiement.id} className="list-group-item border rounded-4 mb-2">
                        <div className="d-flex justify-content-between gap-3">
                          <div>
                            <div className="fw-semibold">{sentenceCase(paiement.modePaiement)}</div>
                            <div className="small text-soft">{formatDate(paiement.datePaiement)}</div>
                          </div>
                          <div className="fw-bold">{formatCurrency(paiement.montant)}</div>
                        </div>
                        <div className="small text-soft mt-2">{paiement.reference || 'Sans référence'}</div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}
          </ResourcePanel>
        </div>
      </div>
    </div>
  )
}

function InputEntry({ label, registration, error }: { label: string; registration: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input className="form-control" {...registration} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}

function DateEntry({ label, registration, error }: { label: string; registration: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input type="date" className="form-control" {...registration} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}

function FactDetail({ title, value }: { title: string; value: string }) {
  return (
    <div className="rounded-4 border p-3 h-100">
      <div className="small text-uppercase fw-bold text-soft mb-2">{title}</div>
      <div className="fw-semibold">{value}</div>
    </div>
  )
}