import { Link, NavLink, Outlet } from 'react-router-dom'
import { BrandMark } from '../ui/BrandMark'

const publicLinks = [
  { to: '/', label: 'Accueil' },
  { to: '/a-propos', label: 'À propos' },
  { to: '/contact', label: 'Contact' },
  { to: '/connexion', label: 'Connexion' },
]

export function PublicLayout() {
  return (
    <div className="page-shell position-relative overflow-hidden">
      <div className="floating-orb floating-orb--warm" />
      <div className="floating-orb floating-orb--cool" />

      <header className="container py-4 py-lg-5">
        <div className="glass-panel rounded-pill px-4 py-3 d-flex align-items-center justify-content-between gap-3 flex-wrap">
          <Link to="/" className="text-reset">
            <BrandMark />
          </Link>

          <nav className="d-flex align-items-center gap-3 gap-lg-4 fw-semibold flex-wrap">
            {publicLinks.map((link) => (
              <NavLink key={link.to} to={link.to} className="text-soft">
                {link.label}
              </NavLink>
            ))}
            <Link to="/inscription" className="btn-premium">
              Demander une démo
            </Link>
          </nav>
        </div>
      </header>

      <main className="container pb-5">
        <Outlet />
      </main>
    </div>
  )
}