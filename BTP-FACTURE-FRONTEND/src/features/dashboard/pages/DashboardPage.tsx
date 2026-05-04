import { useAuthStore } from '../../../app/store/auth-store'

const dashboardMetrics = [
  { title: 'Documents à suivre', value: '18', detail: 'devis et factures nécessitant une action' },
  { title: 'Encaissements attendus', value: '24 580 €', detail: 'solde restant sur les factures émises' },
  { title: 'Chantiers actifs', value: '7', detail: 'opérations en cours cette semaine' },
]

const dashboardFlows = [
  'Créer un client et lui rattacher un chantier',
  'Préparer un devis depuis vos articles et prestations',
  'Transformer un devis accepté en facture puis enregistrer les paiements',
  'Mesurer ce qui reste à encaisser et les documents à relancer',
]

export function DashboardPage() {
  const user = useAuthStore((state) => state.user)

  return (
    <div className="d-flex flex-column gap-4">
      <section className="rounded-5 p-4 p-lg-5 text-white"
        style={{ background: 'linear-gradient(135deg, #12232c 0%, #1f5f73 55%, #d46d2f 130%)' }}>
        <div className="row g-4 align-items-end">
          <div className="col-lg-8">
            <div className="section-kicker text-white opacity-75 mb-2">Tableau de bord</div>
            <h2 className="display-6 fw-bold mb-3">Bonjour {user?.prenom}, votre activité est prête à être pilotée.</h2>
            <p className="mb-0" style={{ opacity: 0.86 }}>
              Cette première version du cockpit centralise déjà la session, les routes métier et la structure prête à consommer les endpoints du backend.
            </p>
          </div>
          <div className="col-lg-4">
            <div className="rounded-4 p-4" style={{ background: 'rgba(255,255,255,0.12)' }}>
              <div className="small text-uppercase fw-bold opacity-75 mb-2">Entreprise active</div>
              <div className="h4 fw-bold mb-1">{user?.tenantNom ?? 'Organisation à configurer'}</div>
              <div className="small opacity-75">Rôle : {user?.role ?? 'N/A'}</div>
            </div>
          </div>
        </div>
      </section>

      <section className="row g-4">
        {dashboardMetrics.map((metric) => (
          <div className="col-lg-4" key={metric.title}>
            <div className="rounded-5 bg-white border p-4 h-100">
              <div className="small text-uppercase fw-bold text-soft mb-2">Indicateur</div>
              <div className="display-6 fw-bold mb-2">{metric.value}</div>
              <div className="fw-semibold mb-2">{metric.title}</div>
              <div className="text-soft small">{metric.detail}</div>
            </div>
          </div>
        ))}
      </section>

      <section className="row g-4">
        <div className="col-lg-7">
          <div className="rounded-5 bg-white border p-4 h-100">
            <div className="section-kicker mb-2">Flux conseillé</div>
            <h3 className="h3 fw-bold mb-4">Le parcours optimal pour démarrer vite.</h3>
            <div className="d-grid gap-3">
              {dashboardFlows.map((flow, index) => (
                <div key={flow} className="d-flex gap-3 align-items-start">
                  <div className="rounded-circle text-white d-inline-flex align-items-center justify-content-center fw-bold"
                    style={{ width: 36, height: 36, background: 'var(--primary)' }}>
                    {index + 1}
                  </div>
                  <div>{flow}</div>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className="col-lg-5">
          <div className="rounded-5 border p-4 h-100" style={{ background: 'var(--secondary-soft)' }}>
            <div className="section-kicker mb-2">Architecture prête</div>
            <h3 className="h3 fw-bold mb-3">Brancher le backend devient mécanique.</h3>
            <p className="text-soft mb-0">
              Les blocs clients, chantiers, devis, factures et paiements sont déjà routés. Il reste à brancher leurs vues de détail, listes paginées et formulaires riches endpoint par endpoint.
            </p>
          </div>
        </div>
      </section>
    </div>
  )
}