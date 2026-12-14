import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiClient, ApiError } from './client'

describe('ApiClient', () => {
  afterEach(() => vi.restoreAllMocks())

  it('sends same-origin credentials and a CSRF token for state changes', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({ id: 'event-1' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )
    const client = new ApiClient('/api/v1', () => 'csrf-123')

    await client.request('/events', { method: 'POST', body: JSON.stringify({ title: 'Dean List' }) })

    expect(fetchMock).toHaveBeenCalledWith('/api/v1/events', expect.objectContaining({
      credentials: 'same-origin',
      headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'csrf-123' }),
    }))
  })

  it('exposes the stable API problem when a request is rejected', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(
      new Response(JSON.stringify({
        status: 403,
        code: 'request_rejected',
        message: 'You do not have access to this event.',
        fieldErrors: {},
      }), { status: 403, headers: { 'Content-Type': 'application/json' } }),
    )
    const client = new ApiClient()

    await expect(client.request('/events/private')).rejects.toMatchObject<Partial<ApiError>>({
      status: 403,
      code: 'request_rejected',
      message: 'You do not have access to this event.',
    })
  })
})
