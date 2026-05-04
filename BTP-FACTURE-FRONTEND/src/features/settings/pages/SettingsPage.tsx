import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'

const upcomingSettings = [
  'Branding entreprise et personnalisation des documents',
  'Configuration des conditions de paiement par défaut',
  'Connexion Stripe, Yousign et fournisseurs documentaires',
  'Préférences de sécurité, comptes et rôles avancés',
]

export function SettingsPage() {
  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro
        kicker="Configuration"
        title="Paramètres"
        description="Cette zone prépare les réglages métier et techniques qui enrichiront progressivement l'application sans remettre en cause la structure actuelle."
      />

      <ResourcePanel title="Feuille de route des réglages" subtitle="Les espaces sont déjà positionnés pour accueillir la suite produit.">
        <div className="row g-4">
          {upcomingSettings.map((setting) => (
            <div className="col-lg-6" key={setting}>
              <div className="rounded-4 border p-4 h-100 bg-white">
                <div className="d-flex align-items-start gap-3">
                  <i className="bi bi-gear-wide-connected fs-4" style={{ color: 'var(--secondary)' }} />
                  <div className="fw-semibold">{setting}</div>
                </div>
              </div>
            </div>
          ))}
        </div>
      </ResourcePanel>
    </div>
  )
}