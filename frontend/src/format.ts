// Turns 2026-12-23 into Dec 23, 2026
export function formatDate(date: string) {
  const [year, month, day] = date.split('-').map(Number)
  return new Date(year, month - 1, day).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  })
}

export function countFish(count: number) {
  return count === 1 ? '1 fish' : `${count} fish`
}
