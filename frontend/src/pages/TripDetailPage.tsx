import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { deleteTrip, getTrip } from '../api'
import ErrorMessage from '../components/ErrorMessage'
import FishTable from '../components/FishTable'
import Loading from '../components/Loading'
import PageTitle from '../components/PageTitle'
import SpotMap from '../components/SpotMap'
import { formatDate } from '../format'
import { describeSpot } from '../map'
import type { Trip } from '../types'

export default function TripDetailPage() {
  const { id } = useParams() // the 1 in /trips/1
  const navigate = useNavigate()
  const [trip, setTrip] = useState<Trip | null>(null)
  const [error, setError] = useState('')
  const [askingToDelete, setAskingToDelete] = useState(false)
  const [deleting, setDeleting] = useState(false)

  useEffect(() => {
    getTrip(id!)
      .then(setTrip)
      .catch((e: Error) => setError(e.message))
  }, [id])

  async function handleDelete() {
    setDeleting(true)
    try {
      await deleteTrip(trip!.id)
      navigate('/')
    } catch (e) {
      setError((e as Error).message)
      setDeleting(false)
    }
  }

  return (
    <>
      <Link to="/">← My trips</Link>
      {error && <ErrorMessage message={error} />}
      {!trip && !error && <Loading what="the trip" />}
      {trip && (
        <>
          <div className="page-header">
            <div>
              <PageTitle>{trip.location}</PageTitle>
              <p className="muted">{formatDate(trip.date)}</p>
            </div>
            <div className="buttons">
              <Link to={`/trips/${trip.id}/edit`} className="button">
                Edit
              </Link>
              <button className="danger" onClick={() => setAskingToDelete(true)}>
                Delete
              </button>
            </div>
          </div>

          {askingToDelete && (
            <div className="card confirm" role="alertdialog" aria-labelledby="delete-question">
              <p id="delete-question">Delete this trip and its fish? This can't be undone.</p>
              <div className="buttons">
                <button className="danger" onClick={handleDelete} disabled={deleting}>
                  {deleting ? 'Deleting…' : 'Yes, delete it'}
                </button>
                <button autoFocus onClick={() => setAskingToDelete(false)} disabled={deleting}>
                  Keep it
                </button>
              </div>
            </div>
          )}

          <section className="card">
            <h2>Fish</h2>
            <FishTable fish={trip.fish} />
          </section>

          {trip.notes && (
            <section className="card">
              <h2>Notes</h2>
              <p className="notes">{trip.notes}</p>
            </section>
          )}

          {trip.spot && (
            <section className="card">
              <h2>Spot</h2>
              <SpotMap spot={trip.spot} />
              <p className="muted">{describeSpot(trip.spot)}</p>
            </section>
          )}
        </>
      )}
    </>
  )
}
