export type ApiProblem = {
  status: number
  code: string
  message: string
  fieldErrors: Record<string, string>
}

export class ApiError extends Error implements ApiProblem {
  readonly status: number
  readonly code: string
  readonly fieldErrors: Record<string, string>

  constructor(problem: ApiProblem) {
    super(problem.message)
    this.name = 'ApiError'
    this.status = problem.status
    this.code = problem.code
    this.fieldErrors = problem.fieldErrors
  }
}

function isStateChange(method: string) {
  return !['GET', 'HEAD', 'OPTIONS'].includes(method.toUpperCase())
}

export class ApiClient {
  constructor(
    private readonly baseUrl = '/api/v1',
    private readonly getCsrfToken: () => string | undefined = () => undefined,
  ) {}

  async request<T>(path: string, options: RequestInit = {}): Promise<T> {
    const method = options.method ?? 'GET'
    const headers: Record<string, string> = {}
    new Headers(options.headers).forEach((value, key) => { headers[key] = value })

    if (options.body && !Object.keys(headers).some((key) => key.toLowerCase() === 'content-type')) {
      headers['Content-Type'] = 'application/json'
    }
    if (isStateChange(method)) {
      const csrfToken = this.getCsrfToken()
      if (csrfToken) headers['X-CSRF-TOKEN'] = csrfToken
    }

    let response: Response
    try {
      response = await fetch(`${this.baseUrl}${path}`, {
        ...options,
        method,
        headers,
        credentials: 'same-origin',
      })
    } catch {
      throw new ApiError({
        status: 0,
        code: 'backend_unavailable',
        message: 'EVENTRA cannot reach the server. Check your connection and try again.',
        fieldErrors: {},
      })
    }

    if (!response.ok) {
      let problem: Partial<ApiProblem> = {}
      if (response.headers.get('Content-Type')?.includes('application/json')) {
        problem = await response.json() as Partial<ApiProblem>
      }
      throw new ApiError({
        status: response.status,
        code: problem.code ?? 'request_rejected',
        message: problem.message ?? 'The request could not be completed.',
        fieldErrors: problem.fieldErrors ?? {},
      })
    }

    if (response.status === 204) return undefined as T
    return response.json() as Promise<T>
  }
}

export const apiClient = new ApiClient()
