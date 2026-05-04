type WorkspacePlaceholderPageProps = {
  title: string
  icon: string
  endpoint: string
  description: string
}

export function WorkspacePlaceholderPage({ title, icon, endpoint, description }: WorkspacePlaceholderPageProps) {
  return (
    <div className="d-flex flex-column gap-4">
      <section className="rounded-5 bg-white border p-4 p-lg-5">
        <div className="d-flex align-items-center gap-3 mb-3">
          <div className="rounded-circle d-inline-flex align-items-center justify-content-center text-white"
            style={{ width: 52, height: 52, background: 'var(--secondary)' }}>
            <i className={`bi ${icon} fs-4`} />
          </div>
          <div>
            <div className="section-kicker mb-1">Module</div>
            <h2 className="h2 fw-bold mb-0">{title}</h2>
          </div>
        </div>
        <p className="text-soft fs-5 mb-4">{description}</p>
        <div className="row g-4">
          <div className="col-lg-7">
            <div className="rounded-4 p-4 border h-100">
              <div className="small text-uppercase fw-bold text-soft mb-2">Backend visé</div>
              <div className="fw-bold mb-2">{endpoint}</div>
              <p className="text-soft mb-0">
                Le routage, le shell applicatif et la sécurité de navigation sont prêts. Cette zone sert maintenant de point d'atterrissage pour la vue métier détaillée.
              </p>
            </div>
          </div>
          <div className="col-lg-5">
            <div className="rounded-4 p-4 h-100 text-white" style={{ background: 'linear-gradient(135deg, #1f5f73 0%, #12232c 100%)' }}>
              <div className="small text-uppercase fw-bold opacity-75 mb-2">Suite prévue</div>
              <ul className="mb-0 ps-3 d-grid gap-2">
                <li>Liste paginée et recherche</li>
                <li>Vue de détail contextualisée</li>
                <li>Formulaires reliés aux DTO backend</li>
              </ul>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}