import { useDeferredValue, useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { articlesApi } from '../../../lib/api/resources'
import { formatCurrency, toNumber } from '../../../lib/utils/format'
import { MetricCard } from '../../../components/ui/MetricCard'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'
import type { ArticlePayload } from '../../../types/business'

const articleSchema = z.object({
  reference: z.string().max(50).optional(),
  designation: z.string().min(1, 'La désignation est obligatoire').max(255),
  description: z.string().optional(),
  unite: z.string().min(1, 'L\'unité est obligatoire').max(20),
  prixUnitaireHt: z.string().min(1, 'Le prix est obligatoire'),
  tauxTva: z.string().min(1, 'Le taux de TVA est obligatoire'),
  categorie: z.string().max(100).optional(),
})

type ArticleFormValues = z.infer<typeof articleSchema>

export function ArticlesPage() {
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const deferredSearch = useDeferredValue(search)

  const form = useForm<ArticleFormValues>({
    resolver: zodResolver(articleSchema),
    defaultValues: {
      reference: '',
      designation: '',
      description: '',
      unite: 'u',
      prixUnitaireHt: '',
      tauxTva: '20',
      categorie: '',
    },
  })

  const articlesQuery = useQuery({
    queryKey: ['articles', page, deferredSearch],
    queryFn: () => articlesApi.list(page, deferredSearch),
  })

  const createMutation = useMutation({
    mutationFn: (payload: ArticlePayload) => articlesApi.create(payload),
    onSuccess: () => {
      form.reset({
        reference: '',
        designation: '',
        description: '',
        unite: 'u',
        prixUnitaireHt: '',
        tauxTva: '20',
        categorie: '',
      })
      queryClient.invalidateQueries({ queryKey: ['articles'] })
    },
  })

  const stats = useMemo(() => {
    const items = articlesQuery.data?.content ?? []
    return {
      total: articlesQuery.data?.totalElements ?? 0,
      actifs: items.filter((item) => item.actif).length,
      categories: new Set(items.map((item) => item.categorie).filter(Boolean)).size,
    }
  }, [articlesQuery.data])

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro kicker="Catalogue" title="Articles" description="Préparez vos prestations et matériaux pour accélérer la création des devis et factures." />

      <div className="row g-4">
        <div className="col-lg-4"><MetricCard label="Articles" value={String(stats.total)} tone="warm" /></div>
        <div className="col-lg-4"><MetricCard label="Actifs visibles" value={String(stats.actifs)} tone="cool" /></div>
        <div className="col-lg-4"><MetricCard label="Catégories" value={String(stats.categories)} /></div>
      </div>

      <div className="row g-4 align-items-start">
        <div className="col-xl-7">
          <ResourcePanel title="Catalogue des prestations" subtitle="Références, prix HT, TVA et unités au même endroit." actions={<input className="form-control" value={search} onChange={(event) => { setPage(0); setSearch(event.target.value) }} placeholder="Rechercher un article" style={{ minWidth: 240 }} />}>
            {articlesQuery.isError ? <div className="alert alert-danger">Impossible de charger le catalogue.</div> : null}
            <div className="table-responsive">
              <table className="table align-middle">
                <thead>
                  <tr>
                    <th>Désignation</th>
                    <th>Unité</th>
                    <th>Prix HT</th>
                    <th>TVA</th>
                    <th>Catégorie</th>
                  </tr>
                </thead>
                <tbody>
                  {(articlesQuery.data?.content ?? []).map((article) => (
                    <tr key={article.id}>
                      <td>
                        <div className="fw-semibold">{article.designation}</div>
                        <div className="small text-soft">{article.reference || 'Sans référence'}</div>
                      </td>
                      <td>{article.unite}</td>
                      <td>{formatCurrency(article.prixUnitaireHt)}</td>
                      <td>{Number(article.tauxTva)} %</td>
                      <td>{article.categorie || 'Non classé'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="d-flex justify-content-between align-items-center mt-3">
              <span className="text-soft small">Page {(articlesQuery.data?.page ?? 0) + 1}</span>
              <div className="btn-group">
                <button className="btn btn-outline-secondary" disabled={!articlesQuery.data || articlesQuery.data.first} onClick={() => setPage((current) => Math.max(0, current - 1))}>Précédent</button>
                <button className="btn btn-outline-secondary" disabled={!articlesQuery.data || articlesQuery.data.last} onClick={() => setPage((current) => current + 1)}>Suivant</button>
              </div>
            </div>
          </ResourcePanel>
        </div>
        <div className="col-xl-5">
          <ResourcePanel title="Créer un article" subtitle="Prêt à alimenter le chiffrage de vos documents.">
            {createMutation.isError ? <div className="alert alert-danger">{(createMutation.error as Error).message}</div> : null}
            <form className="d-grid gap-3" onSubmit={form.handleSubmit((values) => createMutation.mutate({ ...values, prixUnitaireHt: toNumber(values.prixUnitaireHt), tauxTva: toNumber(values.tauxTva) }))}>
              <SimpleField label="Référence" registration={form.register('reference')} error={form.formState.errors.reference?.message} />
              <SimpleField label="Désignation" registration={form.register('designation')} error={form.formState.errors.designation?.message} />
              <div>
                <label className="form-label fw-semibold">Description</label>
                <textarea className="form-control" rows={4} {...form.register('description')} />
              </div>
              <div className="row g-3">
                <div className="col-md-4"><SimpleField label="Unité" registration={form.register('unite')} error={form.formState.errors.unite?.message} /></div>
                <div className="col-md-4"><SimpleField label="Prix HT" registration={form.register('prixUnitaireHt')} error={form.formState.errors.prixUnitaireHt?.message} /></div>
                <div className="col-md-4"><SimpleField label="TVA" registration={form.register('tauxTva')} error={form.formState.errors.tauxTva?.message} /></div>
              </div>
              <SimpleField label="Catégorie" registration={form.register('categorie')} error={form.formState.errors.categorie?.message} />
              <button type="submit" className="btn-premium" disabled={createMutation.isPending}>{createMutation.isPending ? 'Création...' : 'Ajouter au catalogue'}</button>
            </form>
          </ResourcePanel>
        </div>
      </div>
    </div>
  )
}

function SimpleField({ label, registration, error }: { label: string; registration: any; error?: string }) {
  return (
    <div>
      <label className="form-label fw-semibold">{label}</label>
      <input className="form-control" {...registration} />
      <div className="text-danger small mt-1">{error}</div>
    </div>
  )
}