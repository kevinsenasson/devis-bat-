import { Link } from 'react-router-dom'

const advantages = [
  'Création rapide de devis et factures à l’image de votre entreprise',
  'Suivi des paiements, relances et soldes restants en temps réel',
  'Pilotage des chantiers, clients et documents dans un seul cockpit',
]

const modules = [
  {
    title: 'Cycle devis vers facture',
    text: 'Passez du chiffrage au règlement sans ressaisie, avec une logique pensée pour le terrain.',
  },
  {
    title: 'Vision d\'ensemble financière',
    text: 'Repérez instantanément ce qui est signé, émis, encaissé et ce qui doit être relancé.',
  },
  {
    title: 'Expérience premium pour vos équipes',
    text: 'Une interface claire, professionnelle et prête à soutenir une croissance réelle.',
  },
  {
    title: 'Intégrations prêtes à monter en charge',
    text: 'Stripe, Yousign, PDF, OAuth2 et futures briques sont anticipés dans l’architecture.',
  },
]

const metrics = [
  { value: '3x', label: 'plus rapide pour préparer un devis complet' },
  { value: '1', label: 'seul espace pour votre administratif et votre terrain' },
  { value: '0', label: 'perte d\'information entre client, chantier et facturation' },
]

const tutorial = [
  'Créez votre compte et renseignez votre entreprise.',
  'Ajoutez vos clients, articles et chantiers.',
  'Générez vos devis, faites-les évoluer puis transformez-les en factures.',
  'Suivez vos paiements, vos soldes et vos actions prioritaires depuis le tableau de bord.',
]

const testimonials = [
  {
    quote: 'On a enfin une vision claire entre le commercial, le suivi chantier et l\'encaissement. L\'effet sur notre image client est immédiat.',
    author: 'Dirigeant, entreprise générale',
  },
  {
    quote: 'Le vrai gain n\'est pas juste le temps. C\'est la suppression des zones floues entre devis signé, facture émise et paiement reçu.',
    author: 'Responsable administratif, second oeuvre',
  },
]

const salesPillars = [
  'Landing pensée conversion pour vendre la solution dès la première visite',
  'Expérience connectée premium pour rassurer les utilisateurs au quotidien',
  'Architecture prête pour la facturation récurrente, Stripe et la signature électronique',
]

export function LandingPage() {
  return (
    <div className="d-flex flex-column gap-5 pb-5">
      <section className="hero-grid align-items-center py-4 py-lg-5">
        <div>
          <div className="section-kicker mb-3">SaaS BTP premium</div>
          <h1 className="section-title mb-4">
            La plateforme qui transforme vos devis, vos factures et votre image client en avantage concurrentiel.
          </h1>
          <p className="fs-5 text-soft mb-4 pe-lg-5">
            BTP Facture centralise le commerce, l\'administratif et le suivi terrain dans une interface pensée pour vendre plus vite,
            facturer plus proprement et encaisser sans friction.
          </p>

          <div className="d-flex flex-wrap gap-3 mb-4">
            <Link to="/inscription" className="btn-premium">
              Commencer maintenant
            </Link>
            <Link to="/connexion" className="btn-ghost-premium">
              Voir l'espace pro
            </Link>
          </div>

          <div className="d-flex flex-column gap-2">
            {advantages.map((advantage) => (
              <div key={advantage} className="d-flex align-items-start gap-3">
                <i className="bi bi-check2-circle text-success fs-5" />
                <span>{advantage}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="glass-panel rounded-5 p-4 p-lg-5 position-relative overflow-hidden">
          <div className="section-kicker mb-3">Cockpit dirigeant</div>
          <h2 className="h2 fw-bold mb-3">Un front office commercial, un back office financier, un seul outil.</h2>
          <p className="text-soft mb-4">
            Le produit s'adresse aux pros du BTP qui veulent gagner en réactivité sans sacrifier la rigueur.
          </p>

          <div className="metric-grid mb-4">
            {metrics.map((metric) => (
              <div key={metric.label} className="rounded-4 p-3 bg-white border">
                <div className="display-6 fw-bold mb-2" style={{ color: 'var(--primary-strong)' }}>
                  {metric.value}
                </div>
                <div className="small text-soft">{metric.label}</div>
              </div>
            ))}
          </div>

          <div className="rounded-4 p-4" style={{ background: 'linear-gradient(135deg, #12232c 0%, #1f5f73 100%)', color: '#fff' }}>
            <div className="fw-bold mb-2">Prêt pour la vente</div>
            <div className="small" style={{ opacity: 0.82 }}>
              Page publique premium, expérience connectée professionnelle, architecture prête pour abonnement, signature et documents.
            </div>
          </div>
        </div>
      </section>

      <section className="glass-panel rounded-5 p-4 p-lg-5">
        <div className="section-kicker mb-2">Fonctionnalités</div>
        <div className="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4">
          <div>
            <h2 className="section-title mb-2">Pensé pour faire vendre, produire et encaisser.</h2>
            <p className="text-soft mb-0">Chaque écran est là pour fluidifier la chaîne commerciale et administrative.</p>
          </div>
        </div>

        <div className="feature-grid">
          {modules.map((module) => (
            <article key={module.title} className="rounded-5 p-4 bg-white border h-100">
              <div className="small fw-bold text-uppercase mb-3" style={{ color: 'var(--secondary)' }}>
                Module métier
              </div>
              <h3 className="h4 fw-bold mb-3">{module.title}</h3>
              <p className="text-soft mb-0">{module.text}</p>
            </article>
          ))}
        </div>
      </section>

      <section className="glass-panel rounded-5 p-4 p-lg-5">
        <div className="row g-4 align-items-start">
          <div className="col-lg-5">
            <div className="section-kicker mb-2">Tutoriel rapide</div>
            <h2 className="section-title mb-3">Prenez l'outil en main en quelques étapes.</h2>
            <p className="text-soft mb-0">
              La première expérience doit être limpide: comprendre, configurer, produire et facturer rapidement.
            </p>
          </div>
          <div className="col-lg-7">
            <div className="stats-grid">
              {tutorial.map((step, index) => (
                <div key={step} className="rounded-5 p-4 bg-white border h-100">
                  <div className="rounded-circle d-inline-flex align-items-center justify-content-center mb-3 fw-bold text-white"
                    style={{ width: 40, height: 40, background: 'var(--secondary)' }}>
                    {index + 1}
                  </div>
                  <p className="mb-0">{step}</p>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      <section className="glass-panel rounded-5 p-4 p-lg-5">
        <div className="row g-4 align-items-start">
          <div className="col-lg-5">
            <div className="section-kicker mb-2">Pourquoi ça vend</div>
            <h2 className="section-title mb-3">Une proposition claire pour les pros qui veulent structurer leur croissance.</h2>
            <div className="d-grid gap-3">
              {salesPillars.map((pillar) => (
                <div key={pillar} className="d-flex gap-3 align-items-start">
                  <i className="bi bi-stars fs-5" style={{ color: 'var(--primary-strong)' }} />
                  <div>{pillar}</div>
                </div>
              ))}
            </div>
          </div>
          <div className="col-lg-7">
            <div className="testimonial-grid">
              {testimonials.map((testimonial) => (
                <article key={testimonial.author} className="rounded-5 bg-white border p-4 h-100">
                  <div className="fs-4 mb-3" style={{ color: 'var(--primary-strong)' }}>
                    “
                  </div>
                  <p className="mb-4">{testimonial.quote}</p>
                  <div className="small fw-bold text-soft">{testimonial.author}</div>
                </article>
              ))}
            </div>
          </div>
        </div>
      </section>

      <section className="rounded-5 p-4 p-lg-5 text-white" style={{ background: 'linear-gradient(135deg, #12232c 0%, #1f5f73 55%, #d46d2f 130%)' }}>
        <div className="row g-4 align-items-center">
          <div className="col-lg-8">
            <div className="section-kicker text-white opacity-75 mb-2">Prêt à lancer</div>
            <h2 className="section-title mb-3">Passez d'une démo convaincante à un outil métier réellement exploitable.</h2>
            <p className="mb-0" style={{ opacity: 0.82 }}>
              Le front est pensé pour convertir côté public et pour délivrer une expérience pro dès la connexion. Vous n\'avez pas un simple site, vous avez déjà la base d'un vrai produit.
            </p>
          </div>
          <div className="col-lg-4 d-flex justify-content-lg-end">
            <div className="d-flex flex-column gap-3 w-100" style={{ maxWidth: 320 }}>
              <Link to="/inscription" className="btn btn-light btn-lg fw-bold rounded-pill">Créer mon espace</Link>
              <Link to="/connexion" className="btn btn-outline-light btn-lg rounded-pill">Découvrir le cockpit</Link>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}