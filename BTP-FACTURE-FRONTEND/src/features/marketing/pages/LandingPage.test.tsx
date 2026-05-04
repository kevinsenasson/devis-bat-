import { MemoryRouter } from 'react-router-dom'
import { render, screen } from '@testing-library/react'
import { LandingPage } from './LandingPage'

describe('LandingPage', () => {
  it('affiche la proposition de valeur principale', () => {
    render(
      <MemoryRouter>
        <LandingPage />
      </MemoryRouter>,
    )

    expect(
      screen.getByText(/La plateforme qui transforme vos devis, vos factures/i),
    ).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /Commencer maintenant/i })).toBeInTheDocument()
  })
})