export class ApiError extends Error {
  constructor(readonly status: number) { super(`Request failed (${status})`) }
}

export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  if (init.method && !['GET', 'HEAD'].includes(init.method.toUpperCase())) {
    const { token } = await api<{ token: string }>('/csrf')
    headers.set('X-CSRF-TOKEN', token)
  }
  const response = await fetch('/api' + path, { ...init, headers, cache: 'no-store' })
  if (!response.ok) {
    if (response.status === 401 && !init.signal?.aborted) window.dispatchEvent(new Event('session-ended'))
    throw new ApiError(response.status)
  }
  const content = await response.text()
  return content ? JSON.parse(content) as T : undefined as T
}
