import { useEffect, useState } from 'react'
import { api, ApiError } from './api'

function request(code: string) {
  return { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ code }) }
}

export function VisitorPage({ code }: { code: string }) {
  const [attempt, setAttempt] = useState(0)
  const [name, setName] = useState('')
  const [state, setState] = useState<'loading' | 'ready' | 'sending' | 'done' | 'closed' | 'error' | 'unknown'>('loading')

  useEffect(() => {
    const controller = new AbortController()
    api<{ name: string }>('/visitor/lookup', { ...request(code), signal: controller.signal })
      .then(data => { setName(data.name); setState('ready') })
      .catch(error => {
        if (!controller.signal.aborted) setState(error instanceof ApiError && error.status === 404 ? 'closed' : 'error')
      })
    return () => controller.abort()
  }, [code, attempt])

  async function confirm() {
    setState('sending')
    try {
      await api('/visitor/confirm', request(code))
      setState('done')
    } catch (error) {
      setState(error instanceof ApiError && error.status === 404 ? 'closed' : 'unknown')
    }
  }

  return <>
    <header><strong className="brand">EVENTRA</strong></header>
    <main><section className="login">
      <h1>{name || 'Visitor check-in'}</h1>
      {state === 'loading' && <p role="status">Checking link…</p>}
      {state === 'done' && <p role="status">Check-in recorded. Thank you.</p>}
      {(state === 'ready' || state === 'sending') && <>
        <p>Each check-in adds one anonymous submission.</p>
        <button disabled={state === 'sending'} onClick={confirm}>{state === 'sending' ? 'Checking in…' : 'Check In'}</button>
      </>}
      {state === 'closed' && <p role="alert">This link is invalid or check-in is closed.</p>}
      {state === 'unknown' && <p role="alert">We could not verify your check-in. Trying again may count twice.</p>}
      {state === 'error' && <p role="alert">Could not load check-in.</p>}
      {['error', 'closed', 'unknown'].includes(state) &&
        <button onClick={() => { setState('loading'); setAttempt(attempt + 1) }}>Recheck link</button>}
    </section></main>
  </>
}
