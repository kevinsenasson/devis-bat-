export function AboutPage() {
  return (
    <section className="glass-panel rounded-5 p-4 p-lg-5">
      <div className="section-kicker mb-2">À propos</div>
      <h1 className="section-title mb-4">Un produit conçu pour les professionnels qui veulent structurer leur croissance.</h1>
      <p className="text-soft fs-5 mb-4">
        BTP Facture vise à réunir dans une seule expérience les besoins concrets d'un artisan, d'une PME du bâtiment ou d'un dirigeant qui veut reprendre la maîtrise de son administratif.
      </p>
      <div className="row g-4">
        <div className="col-lg-6">
          <div className="rounded-5 bg-white border p-4 h-100">
            <h2 className="h4 fw-bold mb-3">Notre vision</h2>
            <p className="text-soft mb-0">
              Réconcilier l'efficacité terrain et l'image premium côté client, avec une plateforme fiable, claire et directement exploitable.
            </p>
          </div>
        </div>
        <div className="col-lg-6">
          <div className="rounded-5 bg-white border p-4 h-100">
            <h2 className="h4 fw-bold mb-3">Notre promesse</h2>
            <p className="text-soft mb-0">
              Moins de friction, moins d'oublis, plus de vitesse commerciale et une meilleure perception de votre professionnalisme.
            </p>
          </div>
        </div>
      </div>
    </section>
  )
}