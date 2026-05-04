import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import { authApi } from '../../lib/api/auth'
import { useAuthStore } from '../../app/store/auth-store'
import { BrandMark } from '../ui/BrandMark'

const appLinks = [
  { to: '/app/tableau-de-bord', label: 'Tableau de bord', icon: 'bi-speedometer2' },
  { to: '/app/clients', label: 'Clients', icon: 'bi-people' },
  { to: '/app/chantiers', label: 'Chantiers', icon: 'bi-building' },
  { to: '/app/articles', label: 'Articles', icon: 'bi-box-seam' },
  { to: '/app/devis', label: 'Devis', icon: 'bi-file-earmark-text' },
  { to: '/app/factures', label: 'Factures', icon: 'bi-receipt' },
  { to: '/app/paiements', label: 'Paiements', icon: 'bi-cash-coin' },
  { to: '/app/profil', label: 'Profil', icon: 'bi-person-circle' },
  { to: '/app/parametres', label: 'Paramètres', icon: 'bi-sliders' },
]

export function AppShell() {
  const navigate = useNavigate()
  const user = useAuthStore((state) => state.user)
  const setGuest = useAuthStore((state) => state.setGuest)

  const logoutMutation = useMutation({
    mutationFn: authApi.logout,
    onSettled: () => {
      setGuest()
      navigate('/connexion')
    },
  })

  return (
    <div className="app-shell">
      <aside className="sidebar d-flex flex-column gap-4">
        <div>
          <BrandMark />
        </div>

        <div className="glass-panel rounded-4 p-3 text-dark">
          <div className="small text-uppercase fw-bold text-soft mb-2">Compte actif</div>
          <div className="fw-bold">{user?.prenom} {user?.nom}</div>
          <div className="small text-soft">{user?.email}</div>
          <div className="small mt-2">Entreprise : {user?.tenantNom ?? 'À configurer'}</div>
          <div className="small mt-1">Statut setup : {user?.setupComplete ? 'Complet' : 'En attente'}</div>
        </div>

        <nav className="nav flex-column gap-2">
          {appLinks.map((link) => (
            <NavLink key={link.to} to={link.to} className="nav-link d-flex align-items-center gap-2">
              <i className={`bi ${link.icon}`} />
              <span>{link.label}</span>
            </NavLink>
          ))}
        </nav>

        <button
          type="button"
          className="btn btn-outline-light mt-auto"
          onClick={() => logoutMutation.mutate()}
          disabled={logoutMutation.isPending}
        >
          {logoutMutation.isPending ? 'Déconnexion...' : 'Se déconnecter'}
        </button>
      </aside>

      <div className="content-stage">
        <div className="glass-panel rounded-5 p-4 p-lg-5 min-vh-100">
          <div className="topbar mb-4">
            <div>
              <div className="section-kicker mb-2">Espace métier</div>
              <h1 className="h3 mb-1 fw-bold">Pilotez votre activité BTP sans friction</h1>
              <p className="text-soft mb-0">
                Suivez vos devis, factures, paiements et chantiers depuis une interface unique.
              </p>
            </div>
            <div className="d-flex gap-2 flex-wrap">
              <div className="rounded-pill border px-3 py-2 bg-white">
                <span className="small text-soft">Session</span>
                <div className="fw-semibold">Cookies HttpOnly actifs</div>
              </div>
              <div className="rounded-pill border px-3 py-2 bg-white">
                <span className="small text-soft">API</span>
                <div className="fw-semibold">localhost:8081</div>
              </div>
            </div>
          </div>

          <Outlet />
        </div>
      </div>
    </div>
  )
}