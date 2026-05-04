import { z } from 'zod'

export const loginSchema = z.object({
  email: z.email('Format d\'email invalide'),
  password: z.string().min(8, 'Le mot de passe doit contenir au moins 8 caractères'),
})

export const registerSchema = z.object({
  prenom: z.string().min(1, 'Le prénom est obligatoire').max(100),
  nom: z.string().min(1, 'Le nom est obligatoire').max(100),
  email: z.email('Format d\'email invalide'),
  password: z.string().min(8, 'Le mot de passe doit contenir au moins 8 caractères').max(100),
  nomEntreprise: z.string().min(1, 'Le nom de l\'entreprise est obligatoire').max(200),
  siret: z.string().max(14, 'Le SIRET ne peut pas dépasser 14 caractères').optional().or(z.literal('')),
  codePostal: z.string().max(10, 'Le code postal ne peut pas dépasser 10 caractères').optional().or(z.literal('')),
  ville: z.string().max(100, 'La ville ne peut pas dépasser 100 caractères').optional().or(z.literal('')),
})

export type LoginFormValues = z.infer<typeof loginSchema>
export type RegisterFormValues = z.infer<typeof registerSchema>