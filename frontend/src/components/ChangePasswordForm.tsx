import { type FormEvent, useState } from 'react'
import { ApiError, changePassword } from '../api'
import { useFocusFirstError } from '../useFocusFirstError'
import ErrorMessage from './ErrorMessage'
import PasswordField from './PasswordField'

export default function ChangePasswordForm() {
  const [current, setCurrent] = useState('')
  const [next, setNext] = useState('')
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [sending, setSending] = useState(false)
  const [done, setDone] = useState(false)
  const form = useFocusFirstError(fieldErrors)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setSending(true)
    setDone(false)
    setError('')
    setFieldErrors({})
    try {
      await changePassword(current, next)
      setCurrent('')
      setNext('')
      setDone(true)
    } catch (e) {
      setError((e as Error).message)
      if (e instanceof ApiError) setFieldErrors(e.fields)
    }
    setSending(false)
  }

  return (
    <form ref={form} onSubmit={handleSubmit} noValidate>
      <PasswordField
        label="Current password"
        value={current}
        error={fieldErrors.currentPassword}
        onChange={setCurrent}
      />
      <PasswordField
        label="New password (at least 8 characters)"
        value={next}
        error={fieldErrors.newPassword}
        isNew
        onChange={setNext}
      />
      {error && <ErrorMessage message={error} />}
      <p role="status">{done && 'Your password is changed. Other devices are logged out.'}</p>
      <div>
        <button disabled={sending}>{sending ? 'Changing…' : 'Change password'}</button>
      </div>
    </form>
  )
}
