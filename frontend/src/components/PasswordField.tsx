import Field from './Field'

interface Props {
  label: string
  value: string
  error?: string
  isNew?: boolean // tells password managers to suggest one
  onChange: (password: string) => void
}

export default function PasswordField({ label, value, error, isNew, onChange }: Props) {
  return (
    <Field label={label} error={error}>
      <input
        type="password"
        autoComplete={isNew ? 'new-password' : 'current-password'}
        required
        value={value}
        onChange={(e) => onChange(e.target.value)}
      />
    </Field>
  )
}
