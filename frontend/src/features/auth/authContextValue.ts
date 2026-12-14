import { createContext, useContext } from 'react'
import type { SessionUser } from './authApi'

export type AuthContextValue = {
  user: SessionUser | null
  state: 'loading' | 'authenticated' | 'signed-out'
  login: (email: string, password: string) => Promise<SessionUser>
  logout: () => Promise<void>
  changePassword: (currentPassword: string, newPassword: string) => Promise<SessionUser>
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}
