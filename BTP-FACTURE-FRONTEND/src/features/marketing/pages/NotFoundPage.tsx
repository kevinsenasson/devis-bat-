import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <div className="page-shell d-flex align-items-center justify-content-center px-3">
      <div className="glass-panel rounded-5 p-5 text-center" style={{ maxWidth: 720 }}>
        <div className="section-kicker mb-3">Erreur 404</div>
        <h1 className="section-title mb-3">Cette page n'existe pas.</h1>
        <p className="text-soft mb-4">
          Le lien demandé est introuvable. Retournez vers l'accueil ou reconnectez-vous à votre espace métier.
        </p>
        <div className="d-flex justify-content-center gap-3 flex-wrap">
          <Link to="/" className="btn-premium">Retour à l'accueil</Link>
          <Link to="/connexion" className="btn-ghost-premium">Connexion</Link>
        </div>
      </div>
    </div>
  )
}