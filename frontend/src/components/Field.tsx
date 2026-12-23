import { cloneElement, type InputHTMLAttributes, type ReactElement, useId } from 'react'

interface Props {
  label: string
  error?: string
  children: ReactElement<InputHTMLAttributes<HTMLElement>>
}

// A label, its input, and the message under it when something is wrong.
// The ids tie the three together, so a screen reader reads the message along with the input
export default function Field({ label, error, children }: Props) {
  const id = useId()
  const errorId = `${id}-error`

  return (
    <div className={error ? 'field wrong' : 'field'}>
      <label htmlFor={id}>{label}</label>
      {cloneElement(children, {
        id,
        'aria-invalid': error ? true : undefined,
        'aria-describedby': error ? errorId : undefined,
      })}
      {error && (
        <span className="field-error" id={errorId}>
          {error}
        </span>
      )}
    </div>
  )
}
