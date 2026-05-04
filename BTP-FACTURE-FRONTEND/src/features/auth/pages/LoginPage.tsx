import { useEffect } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { authApi } from '../../../lib/api/auth'
import { loginSchema, type LoginFormValues } from '../../../lib/validation/auth'
import { useAuthStore } from '../../../app/store/auth-store'

export function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const setAuthenticated = useAuthStore((state) => state.setAuthenticated)
  const sessionMessage = useAuthStore((state) => state.sessionMessage)
  const clearMessage = useAuthStore((state) => state.clearMessage)
  const form = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: '',
      password: '',
    },
  })

  const loginMutation = useMutation({
    mutationFn: authApi.login,
    onSuccess: (user) => {
      setAuthenticated(user)
      navigate('/app/tableau-de-bord')
    },
  })

  useEffect(() => {
    return () => clearMessage()
  }, [clearMessage])

  return (
    <section className="row justify-content-center py-4 py-lg-5">
      <div className="col-12 col-xl-7">
        <div className="glass-panel auth-card p-4 p-lg-5 position-relative overflow-hidden">
          <div className="section-kicker mb-2">Connexion sécurisée</div>
          <h1 className="section-title mb-3">Retrouvez votre cockpit de gestion.</h1>
          <p className="text-soft mb-4">
            Connectez-vous pour gérer vos devis, factures, paiements et chantiers avec une session basée sur cookies HttpOnly.
          </p>

          {sessionMessage ? <div className="alert alert-warning">{sessionMessage}</div> : null}
          {location.state && 'from' in (location.state as object) ? (
            <div className="alert alert-info">Votre espace nécessite une connexion active.</div>
          ) : null}
          {loginMutation.isError ? (
            <div className="alert alert-danger">
              {(loginMutation.error as Error).message || 'Échec de la connexion.'}
            </div>
          ) : null}

          <form className="d-grid gap-3" onSubmit={form.handleSubmit((values) => loginMutation.mutate(values))}>
            <div>
              <label className="form-label fw-semibold">Email</label>
              <input className="form-control form-control-lg" {...form.register('email')} />
              <div className="text-danger small mt-1">{form.formState.errors.email?.message}</div>
            </div>

            <div>
              <label className="form-label fw-semibold">Mot de passe</label>
              <input type="password" className="form-control form-control-lg" {...form.register('password')} />
              <div className="text-danger small mt-1">{form.formState.errors.password?.message}</div>
            </div>

            <button type="submit" className="btn-premium mt-2" disabled={loginMutation.isPending}>
              {loginMutation.isPending ? 'Connexion...' : 'Se connecter'}
            </button>
          </form>

          <div className="d-flex justify-content-between flex-wrap gap-3 mt-4">
            <span className="text-soft">Google OAuth2 sera branché dès que les clés seront disponibles.</span>
            <Link to="/inscription" className="fw-bold">Créer un compte</Link>
          </div>
        </div>
      </div>
    </section>
  )
}