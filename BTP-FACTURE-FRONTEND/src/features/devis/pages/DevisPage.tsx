import { useEffect, useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { chantiersApi, devisApi } from '../../../lib/api/resources'
import { formatCurrency, formatDate, sentenceCase, toNumber } from '../../../lib/utils/format'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'
import { MetricCard } from '../../../components/ui/MetricCard'
import type { DevisPayload, DevisStatut } from '../../../types/business'

const devisSchema = z.object({
  chantierId: z.string().min(1, 'Le chantier est obligatoire'),
  objet: z.string().max(255).optional(),
  dateEmission: z.string().min(1, 'La date d\'émission est obligatoire'),
  dateValidite: z.string().optional(),
  conditionsPaiement: z.string().optional(),
  notes: z.string().optional(),
  designation: z.string().min(1, 'La désignation est obligatoire'),
  description: z.string().optional(),
  unite: z.string().max(20).optional(),
  quantite: z.string().min(1, 'La quantité est obligatoire'),
  prixUnitaireHt: z.string().min(1, 'Le prix unitaire est obligatoire'),
  tauxTva: z.string().min(1, 'Le taux de TVA est obligatoire'),
  remiseLignePourcent: z.string().optional(),
})

type DevisFormValues = z.infer<typeof devisSchema>

export function DevisPage() {
  const queryClient = useQueryClient()
  const [page] = useState(0)
  const [selectedId, setSelectedId] = useState<number | null>(null)

  const form = useForm<DevisFormValues>({
    resolver: zodResolver(devisSchema),
    defaultValues: {
      chantierId: '',
      objet: '',
      dateEmission: new Date().toISOString().slice(0, 10),
      dateValidite: '',
      conditionsPaiement: 'Règlement à 30 jours',
      notes: '',
      designation: '',
      description: '',
      unite: 'u',
      quantite: '1',
      prixUnitaireHt: '',
      tauxTva: '20',
      remiseLignePourcent: '0',
    },
  })

  const devisListQuery = useQuery({
    queryKey: ['devis', page],
    queryFn: () => devisApi.list(page),
  })
  const chantiersQuery = useQuery({
    queryKey: ['chantiers', 'options-devis'],
    queryFn: () => chantiersApi.list(0),
  })
  const selectedDevisQuery = useQuery({
    queryKey: ['devis', 'detail', selectedId],
    queryFn: () => devisApi.detail(selectedId as number),
    enabled: selectedId !== null,
  })

  useEffect(() => {
    if (!selectedId && devisListQuery.data?.content?.length) {
      setSelectedId(devisListQuery.data.content[0].id)
    }
  }, [devisListQuery.data, selectedId])

  const createMutation = useMutation({
    mutationFn: (payload: DevisPayload) => devisApi.create(payload),
    onSuccess: (devis) => {
      setSelectedId(devis.id)
      queryClient.invalidateQueries({ queryKey: ['devis'] })
    },
  })

  const statusMutation = useMutation({
    mutationFn: ({ id, statut }: { id: number; statut: DevisStatut }) => devisApi.updateStatus(id, statut),
    onSuccess: (devis) => {
      setSelectedId(devis.id)
      queryClient.invalidateQueries({ queryKey: ['devis'] })
    },
  })

  const stats = useMemo(() => {
    const rows = devisListQuery.data?.content ?? []
    return {
      total: devisListQuery.data?.totalElements ?? 0,
      acceptes: rows.filter((row) => row.statut === 'ACCEPTE').length,
      montant: rows.reduce((sum, row) => sum + Number(row.totalTtc), 0),
    }
  }, [devisListQuery.data])

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro kicker="Commerce" title="Devis" description="Suivez vos propositions, visualisez leur rentabilité et faites évoluer leur statut sans friction." />

      <div className="row g-4">
        <div className="col-lg-4"><MetricCard label="Devis" value={String(stats.total)} tone="warm" /></div>
        <div className="col-lg-4"><MetricCard label="Acceptés visibles" value={String(stats.acceptes)} tone="cool" /></div>
        <div className="col-lg-4"><MetricCard label="TTC cumulé" value={formatCurrency(stats.montant)} /></div>
      </div>

      <div className="row g-4 align-items-start">
        <div className="col-xl-5 d-flex flex-column gap-4">
          <ResourcePanel title="Liste des devis" subtitle="Vue rapide du pipe commercial en cours.">
            <div className="list-group list-group-flush">
              {(devisListQuery.data?.content ?? []).map((devis) => (
                <button key={devis.id} type="button" className={`list-group-item list-group-item-action border rounded-4 mb-2 ${selectedId === devis.id ? 'active' : ''}`} onClick={() => setSelectedId(devis.id)}>
                  <div className="d-flex justify-content-between align-items-start gap-3">
                    <div>
                      <div className="fw-bold">{devis.numero}</div>
                      <div className="small opacity-75">{devis.clientNomComplet}</div>
                    </div>
                    <span className={`badge ${selectedId === devis.id ? 'text-bg-light' : 'text-bg-light border'}`}>{sentenceCase(devis.statut)}</span>
                  </div>
                  <div className="small mt-2 opacity-75">{devis.objet || devis.chantierLibelle}</div>
                  <div className="small mt-2 fw-semibold">{formatCurrency(devis.totalTtc)}</div>
                </button>
              ))}
            </div>
          </ResourcePanel>

          <ResourcePanel title="Créer un devis" subtitle="Version initiale avec une ligne de chiffrage manuelle.">
            {createMutation.isError ? <div className="alert alert-danger">{(createMutation.error as Error).message}</div> : null}
            <form className="d-grid gap-3" onSubmit={form.handleSubmit((values) => createMutation.mutate({
              chantierId: Number(values.chantierId),
              objet: values.objet,
              dateEmission: values.dateEmission,
              dateValidite: values.dateValidite,
              conditionsPaiement: values.conditionsPaiement,
              notes: values.notes,
              lignes: [{
                designation: values.designation,
                description: values.description,
                unite: values.unite,
                quantite: toNumber(values.quantite),
                prixUnitaireHt: toNumber(values.prixUnitaireHt),
                tauxTva: toNumber(values.tauxTva),
                remiseLignePourcent: toNumber(values.remiseLignePourcent),
              }],
            }))}>
              <div>
                <label className="form-label fw-semibold">Chantier</label>
                <select className="form-select" {...form.register('chantierId')}>
                  <option value="">Choisir un chantier</option>
                  {(chantiersQuery.data?.content ?? []).map((chantier) => (
                    <option key={chantier.id} value={chantier.id}>{chantier.libelle}</option>
                  ))}
                </select>
                <div className="text-danger small mt-1">{form.formState.errors.chantierId?.message}</div>
              </div>
              <Field label="Objet" registration={form.register('objet')} error={form.formState.errors.objet?.message} />
              <div className="row g-3">
                <div className="col-md-6"><DateInput label="Date émission" registration={form.register('dateEmission')} error={form.formState.errors.dateEmission?.message} /></div>
                <div className="col-md-6"><DateInput label="Date validité" registration={form.register('dateValidite')} error={form.formState.errors.dateValidite?.message} /></div>
              </div>
              <Field label="Conditions de paiement" registration={form.register('conditionsPaiement')} error={form.formState.errors.conditionsPaiement?.message} />
              <Field label="Désignation" registration={form.register('designation')} error={form.formState.errors.designation?.message} />
              <Field label="Description" registration={form.register('description')} error={form.formState.errors.description?.message} />
              <div className="row g-3">
                <div className="col-md-3"><Field label="Unité" registration={form.register('unite')} error={form.formState.errors.unite?.message} /></div>
                <div className="col-md-3"><Field label="Quantité" registration={form.register('quantite')} error={form.formState.errors.quantite?.message} /></div>
                <div className="col-md-3"><Field label="Prix HT" registration={form.register('prixUnitaireHt')} error={form.formState.errors.prixUnitaireHt?.message} /></div>
                <div className="col-md-3"><Field label="TVA" registration={form.register('tauxTva')} error={form.formState.errors.tauxTva?.message} /></div>
              </div>
              <Field label="Remise ligne %" registration={form.register('remiseLignePourcent')} error={form.formState.errors.remiseLignePourcent?.message} />
              <div>
                <label className="form-label fw-semibold">Notes</label>
                <textarea className="form-control" rows={3} {...form.register('notes')} />
              </div>
              <button type="submit" className="btn-premium" disabled={createMutation.isPending}>{createMutation.isPending ? 'Création...' : 'Créer le devis'}</button>
            </form>
          </ResourcePanel>
        </div>

        <div className="col-xl-7">
          <ResourcePanel
            title="Détail du devis"
            subtitle="Lecture métier du document sélectionné."
            actions={selectedDevisQuery.data ? (
              <div className="btn-group">
                {(['ENVOYE', 'ACCEPTE', 'REFUSE'] as DevisStatut[]).map((nextStatus) => (
                  <button key={nextStatus} type="button" className="btn btn-outline-secondary" onClick={() => statusMutation.mutate({ id: selectedDevisQuery.data.id, statut: nextStatus })} disabled={statusMutation.isPending}>
                    {sentenceCase(nextStatus)}
                  </button>
                ))}
              </div>
            ) : null}
          >
            {!selectedDevisQuery.data ? <div className="text-soft">Sélectionnez un devis pour afficher son détail.</div> : (
              <div className="d-flex flex-column gap-4">
                <div className="row g-3">
                  <div className="col-md-6"><Detail title="Numéro" value={selectedDevisQuery.data.numero} /></div>
                  <div className="col-md-6"><Detail title="Statut" value={sentenceCase(selectedDevisQuery.data.statut)} /></div>
                  <div className="col-md-6"><Detail title="Client" value={selectedDevisQuery.data.clientNomComplet} /></div>
                  <div className="col-md-6"><Detail title="Chantier" value={selectedDevisQuery.data.chantierLibelle} /></div>
                  <div className="col-md-6"><Detail title="Émission" value={formatDate(selectedDevisQuery.data.dateEmission)} /></div>
                  <div className="col-md-6"><Detail title="Validité" value={formatDate(selectedDevisQuery.data.dateValidite)} /></div>
                </div>
                <div className="table-responsive">
                  <table className="table align-middle">
                    <thead>
                      <tr>
                        <th>Désignation</th>
                        <th>Qté</th>
                        <th>Prix HT</th>
                        <th>TVA</th>
                        <th>TTC</th>
                      </tr>
                    </thead>
                    <tbody>
                      {selectedDevisQuery.data.lignes.map((line) => (
                        <tr key={line.id}>
                          <td>
                            <div className="fw-semibold">{line.designation}</div>
                            <div className="small text-soft">{line.description || 'Sans description'}</div>
                          </td>
                          <td>{Number(line.quantite)}</td>
                          <td>{formatCurrency(line.prixUnitaireHt)}</td>
                          <td>{Number(line.tauxTva)} %</td>
                          <td>{formatCurrency(line.montantTtc)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
                <div className="row g-3">
                  <div className="col-md-4"><MetricCard label="Total HT" value={formatCurrency(selectedDevisQuery.data.totalHt)} /></div>
                  <div className="col-md-4"><MetricCard label="TVA" value={formatCurrency(selectedDevisQuery.data.totalTva)} tone="cool" /></div>
                  <div className="col-md-4"><MetricCard label="Total TTC" value={formatCurrency(selectedDevisQuery.data.totalTtc)} tone="warm" /></div>
                </div>
              </div>
            )}
          </ResourcePanel>
        </div>
      </div>
    </div>
  )
}

function Field({ label, registration, error }: { label: string; registration: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input className="form-control" {...registration} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}

function DateInput({ label, registration, error }: { label: string; registration: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input type="date" className="form-control" {...registration} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}

function Detail({ title, value }: { title: string; value: string }) {
  return (
    <div className="rounded-4 border p-3 h-100">
      <div className="small text-uppercase fw-bold text-soft mb-2">{title}</div>
      <div className="fw-semibold">{value}</div>
    </div>
  )
}