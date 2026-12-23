interface Props {
  what: string
}

export default function Loading({ what }: Props) {
  return (
    <p className="muted" role="status">
      Loading {what}…
    </p>
  )
}
