import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuthStore } from '../../app/store/auth-store'

export function ProtectedRoute() {
  const status = useAuthStore((state) => state.status)
  const location = useLocation()

  if (status === 'booting') {
    return (
      <div className="page-shell d-flex align-items-center justify-content-center">
        <div className="glass-panel rounded-5 p-5 text-center">
          <div className="spinner-border text-warning mb-3" role="status" />
          <p className="mb-0 fw-semibold">Initialisation de votre session...</p>
        </div>
      </div>
    )
  }

  if (status !== 'authenticated') {
    return <Navigate to="/connexion" replace state={{ from: location.pathname }} />
  }

  return <Outlet />
}