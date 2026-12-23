import { Link } from 'react-router'
import { countFish, formatDate } from '../format'
import { SPECIES_NAMES } from '../species'
import type { Trip } from '../types'

interface Props {
  trip: Trip
}

export default function TripCard({ trip }: Props) {
  // A Set keeps each name once, so two perch only show "Perch" one time
  const species = [...new Set(trip.fish.map((fish) => SPECIES_NAMES[fish.species]))]

  return (
    <Link to={`/trips/${trip.id}`} className="card trip-card">
      <span className="muted">{formatDate(trip.date)}</span>
      <h2>{trip.location}</h2>
      <span>{countFish(trip.fish.length)}</span>
      {species.length > 0 && <span className="muted">{species.join(', ')}</span>}
    </Link>
  )
}
