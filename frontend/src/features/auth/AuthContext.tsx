import type { ReactNode } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import * as authApi from './authApi'
import { AuthContext } from './authContextValue'

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient()
  const session = useQuery({ queryKey: ['session'], queryFn: authApi.getSession, retry: false })
  const loginMutation = useMutation({ mutationFn: ({ email, password }: { email: string; password: string }) => authApi.login(email, password) })
  const logoutMutation = useMutation({ mutationFn: authApi.logout })
  const user = session.data ?? null

  return (
    <AuthContext.Provider value={{
      user,
      state: session.isPending ? 'loading' : user ? 'authenticated' : 'signed-out',
      login: async (email, password) => {
        const authenticatedUser = await loginMutation.mutateAsync({ email, password })
        queryClient.setQueryData(['session'], authenticatedUser)
        return authenticatedUser
      },
      logout: async () => {
        await logoutMutation.mutateAsync()
        queryClient.setQueryData(['session'], null)
      },
      changePassword: async (currentPassword, newPassword) => {
        const updated = await authApi.changePassword(currentPassword, newPassword)
        queryClient.setQueryData(['session'], updated)
        return updated
      },
    }}>
      {children}
    </AuthContext.Provider>
  )
}
