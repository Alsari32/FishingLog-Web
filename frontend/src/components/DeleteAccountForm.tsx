import { type FormEvent, useState } from 'react'
import { ApiError } from '../api'
import { useAuth } from '../AuthContext'
import { useFocusFirstError } from '../useFocusFirstError'
import ErrorMessage from './ErrorMessage'
import PasswordField from './PasswordField'

export default function DeleteAccountForm() {
  const { deleteAccount } = useAuth()
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [sending, setSending] = useState(false)
  const form = useFocusFirstError(fieldErrors)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setError('')
    setFieldErrors({})
    try {
      await deleteAccount(password)
    } catch (e) {
      setError((e as Error).message)
      if (e instanceof ApiError) setFieldErrors(e.fields)
      setSending(false)
    }
  }

  return (
    <form ref={form} onSubmit={handleSubmit} noValidate>
      <PasswordField
        label="Your password"
        value={password}
        error={fieldErrors.password}
        onChange={setPassword}
      />
      {error && <ErrorMessage message={error} />}
      <div>
        <button className="danger" disabled={sending}>
          {sending ? 'Deleting…' : 'Delete my account and all my trips'}
        </button>
      </div>
    </form>
  )
}
