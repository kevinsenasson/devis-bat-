import { useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { chantiersApi, clientsApi } from '../../../lib/api/resources'
import type { ChantierPayload, ChantierStatut } from '../../../types/business'
import { formatDate, sentenceCase } from '../../../lib/utils/format'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'
import { MetricCard } from '../../../components/ui/MetricCard'

const chantierSchema = z.object({
  clientId: z.string().min(1, 'Le client est obligatoire'),
  reference: z.string().max(50).optional(),
  libelle: z.string().min(1, 'Le libellé est obligatoire').max(255),
  adresseChantier: z.string().max(255).optional(),
  villeChantier: z.string().max(100).optional(),
  codePostalChantier: z.string().max(10).optional(),
  dateDebut: z.string().optional(),
  dateFinPrevue: z.string().optional(),
  statut: z.enum(['EN_PREPARATION', 'EN_COURS', 'TERMINE', 'ANNULE']).optional(),
  notes: z.string().optional(),
})

type ChantierFormValues = z.infer<typeof chantierSchema>

export function ChantiersPage() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [statut, setStatut] = useState<ChantierStatut | ''>('')

  const form = useForm<ChantierFormValues>({
    resolver: zodResolver(chantierSchema),
    defaultValues: {
      clientId: '',
      reference: '',
      libelle: '',
      adresseChantier: '',
      villeChantier: '',
      codePostalChantier: '',
      dateDebut: '',
      dateFinPrevue: '',
      statut: 'EN_PREPARATION',
      notes: '',
    },
  })

  const chantiersQuery = useQuery({
    queryKey: ['chantiers', page, statut],
    queryFn: () => chantiersApi.list(page, statut),
  })
  const clientsQuery = useQuery({
    queryKey: ['clients', 'options'],
    queryFn: () => clientsApi.list(0, ''),
  })

  const createMutation = useMutation({
    mutationFn: (payload: ChantierPayload) => chantiersApi.create(payload),
    onSuccess: () => {
      form.reset({
        clientId: '',
        reference: '',
        libelle: '',
        adresseChantier: '',
        villeChantier: '',
        codePostalChantier: '',
        dateDebut: '',
        dateFinPrevue: '',
        statut: 'EN_PREPARATION',
        notes: '',
      })
      queryClient.invalidateQueries({ queryKey: ['chantiers'] })
    },
  })

  const stats = useMemo(() => {
    const rows = chantiersQuery.data?.content ?? []
    return {
      total: chantiersQuery.data?.totalElements ?? 0,
      enCours: rows.filter((item) => item.statut === 'EN_COURS').length,
      termines: rows.filter((item) => item.statut === 'TERMINE').length,
    }
  }, [chantiersQuery.data])

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro kicker="Pilotage terrain" title="Chantiers" description="Gardez une vision opérationnelle claire sur l\'activité, par client, statut et échéance." />

      <div className="row g-4">
        <div className="col-lg-4"><MetricCard label="Chantiers" value={String(stats.total)} tone="cool" /></div>
        <div className="col-lg-4"><MetricCard label="En cours" value={String(stats.enCours)} tone="warm" /></div>
        <div className="col-lg-4"><MetricCard label="Terminés visibles" value={String(stats.termines)} /></div>
      </div>

      <div className="row g-4 align-items-start">
        <div className="col-xl-7">
          <ResourcePanel
            title="Suivi des chantiers"
            subtitle="Filtrez l\'état d'avancement et visualisez les prochaines échéances."
            actions={
              <select
                className="form-select"
                value={statut}
                onChange={(event) => {
                  setPage(0)
                  setStatut(event.target.value as ChantierStatut | '')
                }}
                style={{ minWidth: 220 }}
              >
                <option value="">Tous les statuts</option>
                <option value="EN_PREPARATION">En préparation</option>
                <option value="EN_COURS">En cours</option>
                <option value="TERMINE">Terminé</option>
                <option value="ANNULE">Annulé</option>
              </select>
            }
          >
            {chantiersQuery.isError ? <div className="alert alert-danger">Impossible de charger les chantiers.</div> : null}
            <div className="table-responsive">
              <table className="table align-middle">
                <thead>
                  <tr>
                    <th>Libellé</th>
                    <th>Client</th>
                    <th>Statut</th>
                    <th>Début</th>
                    <th>Fin prévue</th>
                  </tr>
                </thead>
                <tbody>
                  {(chantiersQuery.data?.content ?? []).map((chantier) => (
                    <tr key={chantier.id}>
                      <td>
                        <div className="fw-semibold">{chantier.libelle}</div>
                        <div className="small text-soft">{chantier.reference || 'Sans référence'}</div>
                      </td>
                      <td>{chantier.clientNomComplet}</td>
                      <td><span className="badge text-bg-light border">{sentenceCase(chantier.statut)}</span></td>
                      <td>{formatDate(chantier.dateDebut)}</td>
                      <td>{formatDate(chantier.dateFinPrevue)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="d-flex justify-content-between align-items-center mt-3">
              <span className="text-soft small">Page {(chantiersQuery.data?.page ?? 0) + 1}</span>
              <div className="btn-group">
                <button className="btn btn-outline-secondary" disabled={!chantiersQuery.data || chantiersQuery.data.first} onClick={() => setPage((current) => Math.max(0, current - 1))}>Précédent</button>
                <button className="btn btn-outline-secondary" disabled={!chantiersQuery.data || chantiersQuery.data.last} onClick={() => setPage((current) => current + 1)}>Suivant</button>
              </div>
            </div>
          </ResourcePanel>
        </div>
        <div className="col-xl-5">
          <ResourcePanel title="Créer un chantier" subtitle="Branché sur le DTO backend et la liste de clients existants.">
            {createMutation.isError ? <div className="alert alert-danger">{(createMutation.error as Error).message}</div> : null}
            <form className="d-grid gap-3" onSubmit={form.handleSubmit((values) => createMutation.mutate({ ...values, clientId: Number(values.clientId) }))}>
              <div>
                <label className="form-label fw-semibold">Client</label>
                <select className="form-select" {...form.register('clientId')}>
                  <option value="">Sélectionner un client</option>
                  {(clientsQuery.data?.content ?? []).map((client) => (
                    <option key={client.id} value={client.id}>{client.nomComplet}</option>
                  ))}
                </select>
                <div className="text-danger small mt-1">{form.formState.errors.clientId?.message}</div>
              </div>
              <InlineField label="Référence" registration={form.register('reference')} error={form.formState.errors.reference?.message} />
              <InlineField label="Libellé" registration={form.register('libelle')} error={form.formState.errors.libelle?.message} />
              <InlineField label="Adresse chantier" registration={form.register('adresseChantier')} error={form.formState.errors.adresseChantier?.message} />
              <div className="row g-3">
                <div className="col-md-6"><InlineField label="Ville" registration={form.register('villeChantier')} error={form.formState.errors.villeChantier?.message} /></div>
                <div className="col-md-6"><InlineField label="Code postal" registration={form.register('codePostalChantier')} error={form.formState.errors.codePostalChantier?.message} /></div>
              </div>
              <div className="row g-3">
                <div className="col-md-6"><DateField label="Date de début" registration={form.register('dateDebut')} /></div>
                <div className="col-md-6"><DateField label="Fin prévue" registration={form.register('dateFinPrevue')} /></div>
              </div>
              <div>
                <label className="form-label fw-semibold">Statut</label>
                <select className="form-select" {...form.register('statut')}>
                  <option value="EN_PREPARATION">En préparation</option>
                  <option value="EN_COURS">En cours</option>
                  <option value="TERMINE">Terminé</option>
                  <option value="ANNULE">Annulé</option>
                </select>
              </div>
              <div>
                <label className="form-label fw-semibold">Notes</label>
                <textarea className="form-control" rows={4} {...form.register('notes')} />
              </div>
              <button type="submit" className="btn-premium" disabled={createMutation.isPending}>{createMutation.isPending ? 'Création...' : 'Créer le chantier'}</button>
            </form>
          </ResourcePanel>
        </div>
      </div>
    </div>
  )
}

function InlineField({ label, registration, error }: { label: string; registration: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input className="form-control" {...registration} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}

function DateField({ label, registration }: { label: string; registration: any }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input type="date" className="form-control" {...registration} />
    </div>
  )
}