import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getTrips } from '../api'
import ErrorMessage from '../components/ErrorMessage'
import Loading from '../components/Loading'
import PageTitle from '../components/PageTitle'
import TripCard from '../components/TripCard'
import type { Trip } from '../types'

export default function TripsPage() {
  // null means the trips haven't arrived yet
  const [trips, setTrips] = useState<Trip[] | null>(null)
  const [error, setError] = useState('')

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
      <div className="card-grid">
        {trips?.map((trip) => (
          <TripCard key={trip.id} trip={trip} />
        ))}
      </div>
    </>
  )
}
