import { useEffect, useRef } from 'react'
import { useLocation } from 'react-router'

interface Props {
  children: string
}

// The page's heading, and the title on the browser tab. When someone clicks to a new page, the
// heading gets the focus, so a screen reader says where they are and Tab continues from there
export default function PageTitle({ children }: Props) {
  const heading = useRef<HTMLHeadingElement>(null)
  const { key } = useLocation() // "default" on the first page, which the browser announces itself

  useEffect(() => {
    document.title = `${children} - FishingLog`
  }, [children])

  useEffect(() => {
    if (key !== 'default') heading.current?.focus()
  }, [key])

  return (
    <h1 ref={heading} tabIndex={-1}>
      {children}
    </h1>
  )
}
