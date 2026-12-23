import { type FormEvent, useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { addTrip, ApiError, getTrip, updateTrip } from '../api'
import ErrorMessage from '../components/ErrorMessage'
import Field from '../components/Field'
import FishForm, { type FishDraft } from '../components/FishForm'
import Loading from '../components/Loading'
import PageTitle from '../components/PageTitle'
import SpotPicker from '../components/SpotPicker'
import { today } from '../format'
import type { Spot, TripInput } from '../types'
import { useFocusFirstError } from '../useFocusFirstError'

// One form for both adding (/trips/new) and editing (/trips/1/edit)
export default function TripFormPage() {
  const { id } = useParams() // only there when editing
  const navigate = useNavigate()

  const [location, setLocation] = useState('')
  const [date, setDate] = useState(today())
  const [fish, setFish] = useState<FishDraft[]>([])
  const [notes, setNotes] = useState('')
  const [spot, setSpot] = useState<Spot | null>(null)

  const [loading, setLoading] = useState(id !== undefined)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const form = useFocusFirstError(fieldErrors)

  // Gives every fish its own key, so React can tell them apart when one is removed
  const nextKey = useRef(0)
  const addButton = useRef<HTMLButtonElement>(null)

  // When editing, fill in the form with the saved trip
  useEffect(() => {
    if (!id) return
    getTrip(id)
      .then((trip) => {
        setLocation(trip.location)
        setDate(trip.date)
        setSpot(trip.spot)
        setNotes(trip.notes)
        setFish(
          trip.fish.map((saved) => ({
            key: nextKey.current++,
            species: saved.species,
            weightLbs: String(saved.weightLbs),
            sizeInches: String(saved.sizeInches),
            bait: saved.bait,
          })),
        )
        setLoading(false)
      })
      .catch((e: Error) => setError(e.message))
  }, [id])

  function addFish() {
    setFish([
      ...fish,
      { key: nextKey.current++, species: '', weightLbs: '', sizeInches: '', bait: '' },
    ])
  }

  function changeFish(changed: FishDraft) {
    setFish(fish.map((oneFish) => (oneFish.key === changed.key ? changed : oneFish)))
  }

  function removeFish(key: number) {
    setFish(fish.filter((oneFish) => oneFish.key !== key))
    addButton.current?.focus() // the button that had the focus is gone
    setFieldErrors({}) // the messages are numbered, so they would point at the wrong fish
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault() // stops the browser from reloading the page
    setSaving(true)
    setError('')
    setFieldErrors({})

    const trip: TripInput = {
      location,
      date,
      spot,
      notes,
      fish: fish.map((draft) => ({
        species: draft.species || null,
        weightLbs: Number(draft.weightLbs),
        sizeInches: Number(draft.sizeInches),
        bait: draft.bait,
      })),
    }

    try {
      const saved = id ? await updateTrip(id, trip) : await addTrip(trip)
      navigate(`/trips/${saved.id}`)
    } catch (e) {
      setError((e as Error).message)
      if (e instanceof ApiError) setFieldErrors(e.fields)
      setSaving(false)
    }
  }

  // The backend names a fish field like fish[0].weightLbs. This picks out one fish's messages
  function errorsForFish(index: number) {
    const start = `fish[${index}].`
    return Object.fromEntries(
      Object.entries(fieldErrors)
        .filter(([field]) => field.startsWith(start))
        .map(([field, message]) => [field.slice(start.length), message]),
    )
  }

  const backTo = id ? `/trips/${id}` : '/'

  if (loading) {
    return error ? <ErrorMessage message={error} /> : <Loading what="the trip" />
  }

  return (
    <>
      <PageTitle>{id ? 'Edit trip' : 'Add a trip'}</PageTitle>
      {/* noValidate turns off the browser's own messages, so only the backend's rules show */}
      <form ref={form} onSubmit={handleSubmit} noValidate>
        <section className="card">
          <div className="field-row">
            <Field label="Location" error={fieldErrors.location}>
              <input
                maxLength={100}
                value={location}
                onChange={(e) => setLocation(e.target.value)}
              />
            </Field>
            <Field label="Date" error={fieldErrors.date}>
              <input
                type="date"
                max={today()}
                value={date}
                onChange={(e) => setDate(e.target.value)}
              />
            </Field>
          </div>
        </section>

        <section className="card">
          <h2>Spot</h2>
          <SpotPicker spot={spot} onChange={setSpot} />
        </section>

        <section className="card">
          <h2>Fish</h2>
          {fish.length === 0 && (
            <p className="muted">No fish added. You can save a trip without any.</p>
          )}
          {fish.map((oneFish, index) => (
            <FishForm
              key={oneFish.key}
              fish={oneFish}
              number={index + 1}
              errors={errorsForFish(index)}
              onChange={changeFish}
              onRemove={() => removeFish(oneFish.key)}
            />
          ))}
          <div>
            <button type="button" ref={addButton} onClick={addFish}>
              Add a fish
            </button>
          </div>
        </section>

        <section className="card">
          <Field label="Notes, such as the weather or the water" error={fieldErrors.notes}>
            <textarea
              rows={4}
              maxLength={2000}
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
            />
          </Field>
        </section>

        {error && <ErrorMessage message={error} />}
        <div className="buttons">
          <button className="primary" disabled={saving}>
            {saving ? 'Saving…' : 'Save trip'}
          </button>
          <Link to={backTo} className="button">
            Cancel
          </Link>
        </div>
      </form>
    </>
  )
}
