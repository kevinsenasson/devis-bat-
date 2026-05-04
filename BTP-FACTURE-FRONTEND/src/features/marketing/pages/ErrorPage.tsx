import { Link, useRouteError } from 'react-router-dom'

export function ErrorPage() {
  const error = useRouteError()

  return (
    <div className="page-shell d-flex align-items-center justify-content-center px-3">
      <div className="glass-panel rounded-5 p-5 text-center" style={{ maxWidth: 760 }}>
        <div className="section-kicker mb-3">Erreur globale</div>
        <h1 className="section-title mb-3">Une erreur inattendue s'est produite.</h1>
        <p className="text-soft mb-4">
          {(error as Error | undefined)?.message ?? 'Le routage ou une page a rencontré une erreur non prévue.'}
        </p>
        <Link to="/" className="btn-premium">Revenir à l'accueil</Link>
      </div>
    </div>
  )
}