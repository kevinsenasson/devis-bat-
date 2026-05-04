import { useEffect } from 'react'
import { RouterProvider, createBrowserRouter } from 'react-router-dom'
import { AppShell } from '../../components/layout/AppShell'
import { ProtectedRoute } from '../../components/layout/ProtectedRoute'
import { PublicLayout } from '../../components/layout/PublicLayout'
import { useAuthStore } from '../store/auth-store'
import { authApi } from '../../lib/api/auth'
import { LandingPage } from '../../features/marketing/pages/LandingPage'
import { AboutPage } from '../../features/marketing/pages/AboutPage'
import { ContactPage } from '../../features/marketing/pages/ContactPage'
import { TermsPage } from '../../features/marketing/pages/TermsPage'
import { PrivacyPage } from '../../features/marketing/pages/PrivacyPage'
import { LoginPage } from '../../features/auth/pages/LoginPage'
import { RegisterPage } from '../../features/auth/pages/RegisterPage'
import { DashboardPage } from '../../features/dashboard/pages/DashboardPage'
import { ClientsPage } from '../../features/clients/pages/ClientsPage'
import { ChantiersPage } from '../../features/chantiers/pages/ChantiersPage'
import { ArticlesPage } from '../../features/articles/pages/ArticlesPage'
import { DevisPage } from '../../features/devis/pages/DevisPage'
import { FacturesPage } from '../../features/factures/pages/FacturesPage'
import { PaymentsPage } from '../../features/paiements/pages/PaymentsPage'
import { ProfilePage } from '../../features/profile/pages/ProfilePage'
import { SettingsPage } from '../../features/settings/pages/SettingsPage'
import { NotFoundPage } from '../../features/marketing/pages/NotFoundPage'
import { ErrorPage } from '../../features/marketing/pages/ErrorPage'

const router = createBrowserRouter([
  {
    path: '/',
    element: <PublicLayout />,
    errorElement: <ErrorPage />,
    children: [
      { index: true, element: <LandingPage /> },
      { path: 'a-propos', element: <AboutPage /> },
      { path: 'contact', element: <ContactPage /> },
      { path: 'conditions-utilisation', element: <TermsPage /> },
      { path: 'politique-confidentialite', element: <PrivacyPage /> },
      { path: 'connexion', element: <LoginPage /> },
      { path: 'inscription', element: <RegisterPage /> },
    ],
  },
  {
    path: '/app',
    element: <ProtectedRoute />,
    children: [
      {
        element: <AppShell />,
        children: [
          { path: 'tableau-de-bord', element: <DashboardPage /> },
          { path: 'clients', element: <ClientsPage /> },
          { path: 'chantiers', element: <ChantiersPage /> },
          { path: 'articles', element: <ArticlesPage /> },
          { path: 'devis', element: <DevisPage /> },
          { path: 'factures', element: <FacturesPage /> },
          { path: 'paiements', element: <PaymentsPage /> },
          { path: 'profil', element: <ProfilePage /> },
          { path: 'parametres', element: <SettingsPage /> },
        ],
      },
    ],
  },
  { path: '*', element: <NotFoundPage /> },
])

function AuthBootstrap() {
  const status = useAuthStore((state) => state.status)
  const setAuthenticated = useAuthStore((state) => state.setAuthenticated)
  const setGuest = useAuthStore((state) => state.setGuest)

  useEffect(() => {
    let mounted = true

    if (status !== 'booting') {
      return
    }

    authApi
      .refresh()
      .then((user) => {
        if (mounted) {
          setAuthenticated(user)
        }
      })
      .catch(() => {
        if (mounted) {
          setGuest()
        }
      })

    return () => {
      mounted = false
    }
  }, [setAuthenticated, setGuest, status])

  return <RouterProvider router={router} />
}

export function AppRouter() {
  return <AuthBootstrap />
}