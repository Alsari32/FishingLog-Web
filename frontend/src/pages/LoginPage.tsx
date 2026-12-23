import { type FormEvent, useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router'
import { ApiError } from '../api'
import { useAuth } from '../AuthContext'
import ErrorMessage from '../components/ErrorMessage'
import Field from '../components/Field'
import PageTitle from '../components/PageTitle'

export default function LoginPage() {
  const { account, logIn } = useAuth()
  const { state } = useLocation()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  if (account) {
    return <Navigate to={state?.from ?? '/'} replace />
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setError('')
    try {
      await logIn(email, password)
    } catch (e) {
      const wrongLogin = e instanceof ApiError && e.status === 401
      setError(wrongLogin ? 'Wrong email or password' : (e as Error).message)
      setSending(false)
    }
  }

  return (
    <section className="card account-card">
      <PageTitle>Log in</PageTitle>
      <form onSubmit={handleSubmit}>
        <Field label="Email">
          <input
            type="email"
            autoComplete="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        </Field>
        <Field label="Password">
          <input
            type="password"
            autoComplete="current-password"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </Field>
        {error && <ErrorMessage message={error} />}
        <button className="primary" disabled={sending}>
          {sending ? 'Logging in…' : 'Log in'}
        </button>
      </form>
      <p>
        New here?{' '}
        <Link to="/register" state={state}>
          Create an account
        </Link>
      </p>
    </section>
  )
}
