import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getTrips } from '../api'
import ErrorMessage from '../components/ErrorMessage'
import Field from '../components/Field'
import Loading from '../components/Loading'
import PageTitle from '../components/PageTitle'
import TripCard from '../components/TripCard'
import { SPECIES_NAMES } from '../species'
import type { Trip } from '../types'

export default function TripsPage() {
  // null means the trips haven't arrived yet
  const [trips, setTrips] = useState<Trip[] | null>(null)
  const [error, setError] = useState('')

  const [search, setSearch] = useState('')
  const found = trips?.filter((trip) => matches(trip, search)) ?? []

  // Runs once, when the page opens
  useEffect(() => {
    getTrips()
      .then(setTrips)
      .catch((e: Error) => setError(e.message))
  }, [])

  return (
    <>
      <div className="page-header">
        <PageTitle>My trips</PageTitle>
        <Link to="/trips/new" className="button primary">
          Add a trip
        </Link>
      </div>
      {error && <ErrorMessage message={error} />}
      {!trips && !error && <Loading what="your trips" />}
      {trips?.length === 0 && <p className="empty">No trips yet. Add your first one.</p>}
      {trips && trips.length > 0 && (
        <>
          <Field label="Search by place, fish, bait or notes">
            <input type="search" value={search} onChange={(e) => setSearch(e.target.value)} />
          </Field>
          <p className="muted" role="status">
            {search.trim() && (found.length === 1 ? '1 trip found' : `${found.length} trips found`)}
          </p>
        </>
      )}
      <div className="card-grid">
        {found.map((trip) => (
          <TripCard key={trip.id} trip={trip} />
        ))}
      </div>
    </>
  )
}

// Every word has to be somewhere in the trip, in any order. Capital letters don't matter
function matches(trip: Trip, search: string) {
  const text = [
    trip.location,
    trip.notes,
    ...trip.fish.flatMap((fish) => [SPECIES_NAMES[fish.species], fish.bait]),
  ]
    .join(' ')
    .toLowerCase()
  return search
    .toLowerCase()
    .split(/\s+/)
    .every((word) => text.includes(word))
}
