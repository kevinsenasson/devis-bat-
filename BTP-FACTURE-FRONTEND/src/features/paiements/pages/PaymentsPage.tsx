import { useMemo } from 'react'
import { useQuery } from '@tanstack/react-query'
import { facturesApi } from '../../../lib/api/resources'
import { MetricCard } from '../../../components/ui/MetricCard'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'
import { formatCurrency, formatDate, sentenceCase } from '../../../lib/utils/format'

export function PaymentsPage() {
  const facturesQuery = useQuery({
    queryKey: ['factures', 'payments-overview'],
    queryFn: () => facturesApi.list(0),
  })

  const summary = useMemo(() => {
    const factures = facturesQuery.data?.content ?? []
    return {
      totalFactures: factures.length,
      dejaRegle: factures.reduce((sum, facture) => sum + Number(facture.montantDejaRegle), 0),
      reste: factures.reduce((sum, facture) => sum + Number(facture.soldeRestant), 0),
    }
  }, [facturesQuery.data])

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro
        kicker="Encaissement"
        title="Paiements"
        description="Vue transversale de l'encaissement: ce qui est déjà réglé, ce qui reste dû et quelles factures nécessitent une action."
      />

      <div className="row g-4">
        <div className="col-lg-4"><MetricCard label="Factures visibles" value={String(summary.totalFactures)} tone="cool" /></div>
        <div className="col-lg-4"><MetricCard label="Montant encaissé" value={formatCurrency(summary.dejaRegle)} tone="warm" /></div>
        <div className="col-lg-4"><MetricCard label="Reste à encaisser" value={formatCurrency(summary.reste)} /></div>
      </div>

      <ResourcePanel title="Priorités d'encaissement" subtitle="Les soldes restants sont directement visibles pour orienter vos relances.">
        {facturesQuery.isError ? <div className="alert alert-danger">Impossible de charger la synthèse des paiements.</div> : null}
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Facture</th>
                <th>Statut</th>
                <th>Émise le</th>
                <th>Déjà réglé</th>
                <th>Reste dû</th>
              </tr>
            </thead>
            <tbody>
              {(facturesQuery.data?.content ?? []).map((facture) => (
                <tr key={facture.id}>
                  <td>
                    <div className="fw-semibold">{facture.numero}</div>
                    <div className="small text-soft">{facture.clientNomComplet || 'Client non renseigné'}</div>
                  </td>
                  <td><span className="badge text-bg-light border">{sentenceCase(facture.statut)}</span></td>
                  <td>{formatDate(facture.dateEmission)}</td>
                  <td>{formatCurrency(facture.montantDejaRegle)}</td>
                  <td className="fw-bold">{formatCurrency(facture.soldeRestant)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </ResourcePanel>
    </div>
  )
}