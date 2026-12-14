import { afterEach, describe, expect, it, vi } from 'vitest'

const json = (body: unknown) => new Response(JSON.stringify(body), {
  status: 200,
  headers: { 'Content-Type': 'application/json' },
})

describe('authentication CSRF lifecycle', () => {
  afterEach(() => {
    vi.restoreAllMocks()
    vi.resetModules()
  })

  it('fetches a fresh CSRF token before logging in after logout', async () => {
    const firstUser = { publicId: 'a1', email: 'admin@example.test', displayName: 'Admin', roles: ['SYSTEM_ADMIN'], forcePasswordChange: false }
    const secondUser = { publicId: 'a2', email: 'director@example.test', displayName: 'Director', roles: ['PROGRAM_DIRECTOR'], forcePasswordChange: true }
    const fetchMock = vi.spyOn(globalThis, 'fetch')
      .mockResolvedValueOnce(json({ token: 'csrf-first' }))
      .mockResolvedValueOnce(json(firstUser))
      .mockResolvedValueOnce(new Response(null, { status: 204 }))
      .mockResolvedValueOnce(json({ token: 'csrf-second' }))
      .mockResolvedValueOnce(json(secondUser))

    const auth = await import('./authApi')
    await auth.login('admin@example.test', 'AdminPassword123!')
    await auth.logout()
    const loggedIn = await auth.login('director@example.test', 'DirectorPassword123!')

    expect(fetchMock.mock.calls.map(call => call[0])).toEqual([
      '/api/v1/csrf',
      '/api/v1/session',
      '/api/v1/session',
      '/api/v1/csrf',
      '/api/v1/session',
    ])
    expect(loggedIn.email).toBe('director@example.test')
    expect(fetchMock.mock.calls[4][1]).toEqual(expect.objectContaining({
      headers: expect.objectContaining({ 'X-CSRF-TOKEN': 'csrf-second' }),
    }))
  })
})
