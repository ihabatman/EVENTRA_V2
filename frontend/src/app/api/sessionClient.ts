import { ApiClient } from './client'

let csrfToken: string | undefined
const client = new ApiClient('/api/v1', () => csrfToken)

export function clearCsrfToken() {
  csrfToken = undefined
}

async function ensureCsrf() {
  if (csrfToken) return
  const csrf = await client.request<{ token: string }>('/csrf')
  csrfToken = csrf.token
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  const method = options.method?.toUpperCase() ?? 'GET'
  if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) await ensureCsrf()
  return client.request<T>(path, options)
}
