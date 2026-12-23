import type { ReactNode } from 'react'

interface Props {
  label: string
  error?: string
  children: ReactNode
}

// A label, its input, and the message under it when something is wrong
export default function Field({ label, error, children }: Props) {
  return (
    <label className={error ? 'field wrong' : 'field'}>
      <span>{label}</span>
      {children}
      {error && (
        <span className="field-error" role="alert">
          {error}
        </span>
      )}
    </label>
  )
}
