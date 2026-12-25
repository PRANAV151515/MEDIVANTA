import { createContext } from 'react'
import type { User } from '../lib/types'

export type AuthState = {
  user: User | null
  loading: boolean
  signIn: (email: string, password: string) => Promise<User>
  signOut: () => void
}

export const AuthContext = createContext<AuthState | null>(null)