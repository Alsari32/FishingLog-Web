import { type FormEvent, useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router'
import { ApiError } from '../api'
import { useAuth } from '../AuthContext'
import ErrorMessage from '../components/ErrorMessage'
import Field from '../components/Field'
import PageTitle from '../components/PageTitle'
import { useFocusFirstError } from '../useFocusFirstError'

export default function RegisterPage() {
  const { account, register } = useAuth()
  const { state } = useLocation()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const form = useFocusFirstError(fieldErrors)
  const [sending, setSending] = useState(false)

  if (account) {
    return <Navigate to={state?.from ?? '/'} replace />
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setError('')
    setFieldErrors({})
    try {
      await register(email, password)
    } catch (e) {
      setError((e as Error).message)
      if (e instanceof ApiError) setFieldErrors(e.fields)
      setSending(false)
    }
  }

  return (
    <section className="card account-card">
      <PageTitle>Create an account</PageTitle>
      <form ref={form} onSubmit={handleSubmit} noValidate>
        <Field label="Email" error={fieldErrors.email}>
          <input
            type="email"
            autoComplete="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        </Field>
        <Field label="Password (at least 8 characters)" error={fieldErrors.password}>
          <input
            type="password"
            autoComplete="new-password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </Field>
        <p className="muted">
          By creating an account you agree to the <Link to="/terms">terms</Link> and confirm that
          you are at least 13. The <Link to="/privacy">privacy page</Link> says what is saved.
        </p>
        {error && <ErrorMessage message={error} />}
        <button className="primary" disabled={sending}>
          {sending ? 'Creating…' : 'Create account'}
        </button>
      </form>
      <p>
        Already have an account?{' '}
        <Link to="/login" state={state}>
          Log in
        </Link>
      </p>
    </section>
  )
}
