export function ContactPage() {
  return (
    <section className="glass-panel rounded-5 p-4 p-lg-5">
      <div className="section-kicker mb-2">Contact</div>
      <h1 className="section-title mb-4">Parlons de votre organisation et de vos objectifs.</h1>
      <div className="row g-4">
        <div className="col-lg-6">
          <div className="rounded-5 bg-white border p-4 h-100">
            <h2 className="h4 fw-bold mb-3">Besoin commercial</h2>
            <p className="text-soft mb-2">Obtenir une démonstration ou préparer un déploiement.</p>
            <p className="mb-0 fw-semibold">contact@btpfacture.fr</p>
          </div>
        </div>
        <div className="col-lg-6">
          <div className="rounded-5 bg-white border p-4 h-100">
            <h2 className="h4 fw-bold mb-3">Accompagnement</h2>
            <p className="text-soft mb-2">Cadrage de flux, montée en charge et mise en production.</p>
            <p className="mb-0 fw-semibold">support@btpfacture.fr</p>
          </div>
        </div>
      </div>
    </section>
  )
}