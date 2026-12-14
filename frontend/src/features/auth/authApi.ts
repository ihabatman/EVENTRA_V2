import { ApiError } from '../../app/api/client'
import { apiRequest, clearCsrfToken } from '../../app/api/sessionClient'

export type AccountRole = 'SYSTEM_ADMIN' | 'PROGRAM_DIRECTOR' | 'HIGH_COMMITTEE' | 'DEPARTMENT_LEADER' | 'COMMITTEE_MEMBER'

export type SessionUser = {
  publicId: string
  email: string
  displayName: string
  roles: AccountRole[]
  forcePasswordChange: boolean
}

export async function getSession(): Promise<SessionUser | null> {
  try {
    return await apiRequest<SessionUser>('/session')
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return null
    throw error
  }
}

export async function login(email: string, password: string): Promise<SessionUser> {
  return apiRequest<SessionUser>('/session', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  })
}

export async function logout(): Promise<void> {
  try {
    await apiRequest<void>('/session', { method: 'DELETE' })
  } finally {
    clearCsrfToken()
  }
}

export async function changePassword(currentPassword: string, newPassword: string): Promise<SessionUser> {
  return apiRequest<SessionUser>('/session/password', { method: 'POST', body: JSON.stringify({ currentPassword, newPassword }) })
}
