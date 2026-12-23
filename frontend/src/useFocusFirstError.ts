import { useEffect, useRef } from 'react'

// Put the returned ref on a form. When new messages come in, the first wrong field gets the focus
export function useFocusFirstError(fieldErrors: Record<string, string>) {
  const form = useRef<HTMLFormElement>(null)

  useEffect(() => {
    form.current?.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus()
  }, [fieldErrors])

  return form
}
