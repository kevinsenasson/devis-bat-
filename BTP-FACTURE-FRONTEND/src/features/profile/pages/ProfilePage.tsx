import { useAuthStore } from '../../../app/store/auth-store'
import { PageIntro } from '../../../components/ui/PageIntro'
import { ResourcePanel } from '../../../components/ui/ResourcePanel'

export function ProfilePage() {
  const user = useAuthStore((state) => state.user)

  return (
    <div className="d-flex flex-column gap-4">
      <PageIntro
        kicker="Compte"
        title="Profil"
        description="Retrouvez les informations de session exposées par le backend et la place de votre compte dans l'organisation."
      />

      <div className="row g-4">
        <div className="col-lg-6">
          <ResourcePanel title="Identité" subtitle="Informations utilisateur renvoyées par le endpoint d'authentification.">
            <dl className="row mb-0">
              <dt className="col-sm-4">Prénom</dt>
              <dd className="col-sm-8">{user?.prenom}</dd>
              <dt className="col-sm-4">Nom</dt>
              <dd className="col-sm-8">{user?.nom}</dd>
              <dt className="col-sm-4">Email</dt>
              <dd className="col-sm-8">{user?.email}</dd>
              <dt className="col-sm-4">Rôle</dt>
              <dd className="col-sm-8">{user?.role}</dd>
            </dl>
          </ResourcePanel>
        </div>
        <div className="col-lg-6">
          <ResourcePanel title="Organisation" subtitle="État courant du tenant tel qu'exposé au frontend.">
            <dl className="row mb-0">
              <dt className="col-sm-4">Entreprise</dt>
              <dd className="col-sm-8">{user?.tenantNom ?? 'Non configurée'}</dd>
              <dt className="col-sm-4">Tenant ID</dt>
              <dd className="col-sm-8">{user?.tenantId ?? 'N/A'}</dd>
              <dt className="col-sm-4">Setup</dt>
              <dd className="col-sm-8">{user?.setupComplete ? 'Complet' : 'À finaliser'}</dd>
            </dl>
          </ResourcePanel>
        </div>
      </div>
    </div>
  )
}