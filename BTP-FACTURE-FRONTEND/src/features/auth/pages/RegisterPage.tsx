import { Link, useNavigate } from 'react-router-dom'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import type { FormEvent } from 'react'
import { authApi } from '../../../lib/api/auth'
import { registerSchema, type RegisterFormValues } from '../../../lib/validation/auth'
import { useAuthStore } from '../../../app/store/auth-store'

export function RegisterPage() {
  const navigate = useNavigate()
  const setAuthenticated = useAuthStore((state) => state.setAuthenticated)
  const form = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      prenom: '',
      nom: '',
      email: '',
      password: '',
      nomEntreprise: '',
      siret: '',
      codePostal: '',
      ville: '',
    },
  })

  const registerMutation = useMutation({
    mutationFn: authApi.register,
    onSuccess: (user) => {
      setAuthenticated(user)
      navigate('/app/tableau-de-bord')
    },
  })

  const handleRegisterSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    void form.handleSubmit((values) => registerMutation.mutate(values))(event)
  }

  return (
    <section className="row justify-content-center py-4 py-lg-5">
      <div className="col-12 col-xl-9">
        <div className="glass-panel rounded-5 p-4 p-lg-5">
          <div className="section-kicker mb-2">Inscription</div>
          <h1 className="section-title mb-3">Lancez votre espace BTP en quelques minutes.</h1>
          <p className="text-soft mb-4">
            Créez votre compte, votre entreprise, puis basculez immédiatement vers l'espace de gestion.
          </p>

          {registerMutation.isError ? (
            <div className="alert alert-danger">
              {(registerMutation.error as Error).message || 'Échec de l\'inscription.'}
            </div>
          ) : null}

          <form className="row g-3" method="post" onSubmit={handleRegisterSubmit}>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Prénom</label>
              <input className="form-control form-control-lg" {...form.register('prenom')} />
              <div className="text-danger small mt-1">{form.formState.errors.prenom?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Nom</label>
              <input className="form-control form-control-lg" {...form.register('nom')} />
              <div className="text-danger small mt-1">{form.formState.errors.nom?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Email</label>
              <input className="form-control form-control-lg" {...form.register('email')} />
              <div className="text-danger small mt-1">{form.formState.errors.email?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Mot de passe</label>
              <input type="password" className="form-control form-control-lg" {...form.register('password')} />
              <div className="text-danger small mt-1">{form.formState.errors.password?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Entreprise</label>
              <input className="form-control form-control-lg" {...form.register('nomEntreprise')} />
              <div className="text-danger small mt-1">{form.formState.errors.nomEntreprise?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">SIRET</label>
              <input className="form-control form-control-lg" {...form.register('siret')} />
              <div className="text-danger small mt-1">{form.formState.errors.siret?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Code postal</label>
              <input className="form-control form-control-lg" {...form.register('codePostal')} />
              <div className="text-danger small mt-1">{form.formState.errors.codePostal?.message}</div>
            </div>
            <div className="col-md-6">
              <label className="form-label fw-semibold">Ville</label>
              <input className="form-control form-control-lg" {...form.register('ville')} />
              <div className="text-danger small mt-1">{form.formState.errors.ville?.message}</div>
            </div>
            <div className="col-12 d-flex justify-content-between align-items-center flex-wrap gap-3 mt-3">
              <Link to="/connexion" className="fw-bold">J'ai déjà un compte</Link>
              <button type="submit" className="btn-premium" disabled={registerMutation.isPending}>
                {registerMutation.isPending ? 'Création...' : 'Créer mon espace'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </section>
  )
}