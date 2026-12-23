import { useEffect, useState } from 'react'
import { getStats, getTrips } from '../api'
import ErrorMessage from '../components/ErrorMessage'
import Loading from '../components/Loading'
import PageTitle from '../components/PageTitle'
import SpeciesChart from '../components/SpeciesChart'
import StatCard from '../components/StatCard'
import TripsMap from '../components/TripsMap'
import type { Stats, Trip } from '../types'

export default function StatsPage() {
  const [stats, setStats] = useState<Stats | null>(null)
  const [trips, setTrips] = useState<Trip[]>([])
  const [error, setError] = useState('')

  // Asks for both at the same time, and shows the page when both are here
  useEffect(() => {
    Promise.all([getStats(), getTrips()])
      .then(([newStats, newTrips]) => {
        setStats(newStats)
        setTrips(newTrips)
      })
      .catch((e: Error) => setError(e.message))
  }, [])

  return (
    <>
      <PageTitle>Stats</PageTitle>
      {error && <ErrorMessage message={error} />}
      {!stats && !error && <Loading what="your stats" />}
      {stats && (
        <>
          <div className="stat-grid">
            <StatCard label="Trips" value={stats.totalTrips} />
            <StatCard label="Fish caught" value={stats.totalFish} />
            <StatCard label="Best location" value={stats.bestLocation ?? 'None yet'} />
            <StatCard label="Best bait" value={stats.bestBait ?? 'None yet'} />
          </div>

          <section className="card">
            <h2>Fish by species</h2>
            {stats.totalFish > 0 ? (
              <SpeciesChart counts={stats.fishBySpecies} />
            ) : (
              <p className="muted">Add a trip with fish and they show up here.</p>
            )}
          </section>

          <section className="card">
            <h2>Where you fished</h2>
            <TripsMap trips={trips} />
          </section>
        </>
      )}
    </>
  )
}
