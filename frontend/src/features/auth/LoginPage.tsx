import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { ApiError } from '../../app/api/client'
import './auth.css'

type LoginFields = { email: string; password: string }
type LoginPageProps = { onLogin: (email: string, password: string) => Promise<unknown> }

export function LoginPage({ onLogin }: LoginPageProps) {
  const [serverError, setServerError] = useState<string | null>(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<LoginFields>()

  const submit = handleSubmit(async ({ email, password }) => {
    setServerError(null)
    try {
      await onLogin(email.trim(), password)
    } catch (error) {
      setServerError(error instanceof ApiError || error instanceof Error
        ? error.message
        : 'Sign in could not be completed. Try again.')
    }
  })

  return (
    <main className="auth-page">
      <section className="auth-intro" aria-labelledby="eventra-title">
        <span className="auth-kicker">UniKL MIIT event operations</span>
        <h1 id="eventra-title">EVENTRA</h1>
        <p>Plan events, coordinate committees and preserve each operational decision in one accountable workspace.</p>
      </section>
      <section className="auth-card" aria-labelledby="sign-in-title">
        <h2 id="sign-in-title">Sign in to continue</h2>
        <p className="muted">Use the prototype account provided by the system administrator.</p>
        {serverError && <div className="form-alert" role="alert">{serverError}</div>}
        <form onSubmit={submit} noValidate>
          <label htmlFor="email">Email address</label>
          <input id="email" type="email" autoComplete="username" aria-invalid={Boolean(errors.email)}
            {...register('email', {
              required: 'Enter your email address.',
              pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Enter a valid email address.' },
            })} />
          {errors.email && <p className="field-error">{errors.email.message}</p>}

          <label htmlFor="password">Password</label>
          <input id="password" type="password" autoComplete="current-password" aria-invalid={Boolean(errors.password)}
            {...register('password', { required: 'Enter your password.' })} />
          {errors.password && <p className="field-error">{errors.password.message}</p>}

          <button className="primary-button" type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Signing in…' : 'Sign in'}
          </button>
        </form>
      </section>
    </main>
  )
}
