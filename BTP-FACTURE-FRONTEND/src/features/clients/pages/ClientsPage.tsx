import { useDeferredValue, useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { clientsApi } from '../../../lib/api/resources'
import { formatDate, sentenceCase } from '../../../lib/utils/format'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'
import { MetricCard } from '../../../components/ui/MetricCard'
import type { Client, ClientPayload } from '../../../types/business'

const clientSchema = z.object({
  typeClient: z.enum(['PARTICULIER', 'PROFESSIONNEL']),
  prenom: z.string().max(100).optional(),
  nom: z.string().max(100).optional(),
  raisonSociale: z.string().max(200).optional(),
  siret: z.string().max(14).optional(),
  adresse: z.string().max(255).optional(),
  ville: z.string().max(100).optional(),
  codePostal: z.string().max(10).optional(),
  telephone: z.string().max(20).optional(),
  email: z.email('Format d\'email invalide').optional().or(z.literal('')),
  notes: z.string().optional(),
})

type ClientFormValues = z.infer<typeof clientSchema>

export function ClientsPage() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const deferredSearch = useDeferredValue(search)

  const form = useForm<ClientFormValues>({
    resolver: zodResolver(clientSchema),
    defaultValues: {
      typeClient: 'PARTICULIER',
      prenom: '',
      nom: '',
      raisonSociale: '',
      siret: '',
      adresse: '',
      ville: '',
      codePostal: '',
      telephone: '',
      email: '',
      notes: '',
    },
  })

  const typeClient = form.watch('typeClient')

  const clientsQuery = useQuery({
    queryKey: ['clients', page, deferredSearch],
    queryFn: () => clientsApi.list(page, deferredSearch),
  })

  const createClientMutation = useMutation({
    mutationFn: (payload: ClientPayload) => clientsApi.create(payload),
    onSuccess: () => {
      form.reset({
        typeClient: 'PARTICULIER',
        prenom: '',
        nom: '',
        raisonSociale: '',
        siret: '',
        adresse: '',
        ville: '',
        codePostal: '',
        telephone: '',
        email: '',
        notes: '',
      })
      queryClient.invalidateQueries({ queryKey: ['clients'] })
    },
  })

  const metrics = useMemo(() => {
    const clients = clientsQuery.data?.content ?? []
    const pros = clients.filter((client) => client.typeClient === 'PROFESSIONNEL').length
    const actifs = clients.filter((client) => client.actif).length

    return {
      total: clientsQuery.data?.totalElements ?? 0,
      actifs,
      pros,
    }
  }, [clientsQuery.data])

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro
        kicker="CRM BTP"
        title="Clients"
        description="Centralisez vos particuliers et professionnels, créez des fiches propres et retrouvez-les instantanément."
      />

      <div className="row g-4">
        <div className="col-lg-4"><MetricCard label="Clients suivis" value={String(metrics.total)} tone="warm" /></div>
        <div className="col-lg-4"><MetricCard label="Clients actifs" value={String(metrics.actifs)} tone="cool" /></div>
        <div className="col-lg-4"><MetricCard label="Professionnels" value={String(metrics.pros)} /></div>
      </div>

      <div className="row g-4 align-items-start">
        <div className="col-xl-7">
          <ResourcePanel
            title="Base clients"
            subtitle="Recherche, statut et informations essentielles pour préparer rapidement vos documents."
            actions={
              <input
                value={search}
                onChange={(event) => {
                  setPage(0)
                  setSearch(event.target.value)
                }}
                className="form-control"
                placeholder="Rechercher un client"
                style={{ minWidth: 240 }}
              />
            }
          >
            {clientsQuery.isLoading ? <div>Chargement...</div> : null}
            {clientsQuery.isError ? <div className="alert alert-danger">Impossible de charger les clients.</div> : null}

            <div className="table-responsive">
              <table className="table align-middle">
                <thead>
                  <tr>
                    <th>Nom</th>
                    <th>Type</th>
                    <th>Coordonnées</th>
                    <th>Créé le</th>
                    <th>État</th>
                  </tr>
                </thead>
                <tbody>
                  {(clientsQuery.data?.content ?? []).map((client) => (
                    <ClientRow key={client.id} client={client} />
                  ))}
                </tbody>
              </table>
            </div>

            <div className="d-flex justify-content-between align-items-center mt-3">
              <span className="text-soft small">Page {(clientsQuery.data?.page ?? 0) + 1} sur {Math.max(clientsQuery.data?.totalPages ?? 1, 1)}</span>
              <div className="btn-group">
                <button className="btn btn-outline-secondary" disabled={!clientsQuery.data || clientsQuery.data.first} onClick={() => setPage((current) => Math.max(0, current - 1))}>Précédent</button>
                <button className="btn btn-outline-secondary" disabled={!clientsQuery.data || clientsQuery.data.last} onClick={() => setPage((current) => current + 1)}>Suivant</button>
              </div>
            </div>
          </ResourcePanel>
        </div>

        <div className="col-xl-5">
          <ResourcePanel title="Créer un client" subtitle="Formulaire aligné sur le DTO backend.">
            {createClientMutation.isError ? <div className="alert alert-danger">{(createClientMutation.error as Error).message}</div> : null}

            <form className="d-grid gap-3" onSubmit={form.handleSubmit((values) => createClientMutation.mutate(values))}>
              <div>
                <label className="form-label fw-semibold">Type</label>
                <select className="form-select" {...form.register('typeClient')}>
                  <option value="PARTICULIER">Particulier</option>
                  <option value="PROFESSIONNEL">Professionnel</option>
                </select>
              </div>

              {typeClient === 'PARTICULIER' ? (
                <div className="row g-3">
                  <div className="col-md-6"><Field label="Prénom" register={form.register('prenom')} error={form.formState.errors.prenom?.message} /></div>
                  <div className="col-md-6"><Field label="Nom" register={form.register('nom')} error={form.formState.errors.nom?.message} /></div>
                </div>
              ) : (
                <div className="row g-3">
                  <div className="col-12"><Field label="Raison sociale" register={form.register('raisonSociale')} error={form.formState.errors.raisonSociale?.message} /></div>
                  <div className="col-12"><Field label="SIRET" register={form.register('siret')} error={form.formState.errors.siret?.message} /></div>
                </div>
              )}

              <Field label="Adresse" register={form.register('adresse')} error={form.formState.errors.adresse?.message} />
              <div className="row g-3">
                <div className="col-md-6"><Field label="Ville" register={form.register('ville')} error={form.formState.errors.ville?.message} /></div>
                <div className="col-md-6"><Field label="Code postal" register={form.register('codePostal')} error={form.formState.errors.codePostal?.message} /></div>
              </div>
              <div className="row g-3">
                <div className="col-md-6"><Field label="Téléphone" register={form.register('telephone')} error={form.formState.errors.telephone?.message} /></div>
                <div className="col-md-6"><Field label="Email" register={form.register('email')} error={form.formState.errors.email?.message} /></div>
              </div>
              <div>
                <label className="form-label fw-semibold">Notes</label>
                <textarea className="form-control" rows={4} {...form.register('notes')} />
              </div>

              <button type="submit" className="btn-premium" disabled={createClientMutation.isPending}>
                {createClientMutation.isPending ? 'Création...' : 'Ajouter le client'}
              </button>
            </form>
          </ResourcePanel>
        </div>
      </div>
    </div>
  )
}

function ClientRow({ client }: { client: Client }) {
  return (
    <tr>
      <td>
        <div className="fw-semibold">{client.nomComplet}</div>
        <div className="small text-soft">{client.adresse || 'Adresse non renseignée'}</div>
      </td>
      <td>{sentenceCase(client.typeClient)}</td>
      <td>
        <div>{client.email || 'Email absent'}</div>
        <div className="small text-soft">{client.telephone || 'Téléphone absent'}</div>
      </td>
      <td>{formatDate(client.createdAt)}</td>
      <td>
        <span className={`badge ${client.actif ? 'text-bg-success' : 'text-bg-secondary'}`}>
          {client.actif ? 'Actif' : 'Archivé'}
        </span>
      </td>
    </tr>
  )
}

function Field({ label, register, error }: { label: string; register: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input className="form-control" {...register} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}