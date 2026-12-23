import { type KeyboardEvent, useEffect, useState } from 'react'
import { CircleMarker, MapContainer, useMap, useMapEvents } from 'react-leaflet'
import { searchPlace } from '../api'
import { DETROIT, markerStyle, toLatLng } from '../map'
import type { Spot } from '../types'
import Field from './Field'
import MapTiles from './MapTiles'

interface Props {
  spot: Spot | null
  onChange: (spot: Spot | null) => void
}

// The search box and the map on the trip form
export default function SpotPicker({ spot, onChange }: Props) {
  const [placeName, setPlaceName] = useState('')
  const [found, setFound] = useState<Spot | null>(null)
  const [searching, setSearching] = useState(false)
  const [error, setError] = useState('')

  async function handleSearch() {
    if (!placeName.trim() || searching) return
    setSearching(true)
    setError('')
    try {
      const place = await searchPlace(placeName)
      setFound(place)
      onChange(place)
    } catch (e) {
      setError((e as Error).message)
    }
    setSearching(false)
  }

  function handleKeyDown(event: KeyboardEvent) {
    if (event.key === 'Enter') {
      event.preventDefault() // Enter would save the whole trip
      handleSearch()
    }
  }

  return (
    <>
      <div className="search-row">
        <Field label="Search for a place" error={error}>
          <input
            value={placeName}
            onChange={(e) => setPlaceName(e.target.value)}
            onKeyDown={handleKeyDown}
          />
        </Field>
        <button type="button" onClick={handleSearch} disabled={searching}>
          {searching ? 'Searching…' : 'Search'}
        </button>
      </div>

      <MapContainer
        center={toLatLng(spot ?? DETROIT)}
        zoom={spot ? 13 : 9}
        scrollWheelZoom={false}
        className="map"
      >
        <MapTiles />
        <ClickHandler onPick={onChange} />
        <MoveTo place={found} />
        {spot && <CircleMarker center={toLatLng(spot)} {...markerStyle} />}
      </MapContainer>

      <div className="spot-status">
        <span className="muted">
          {spot
            ? `Spot: ${spot.latitude.toFixed(5)}, ${spot.longitude.toFixed(5)}`
            : 'Click the map to mark where you fished. You can also skip this.'}
        </span>
        {spot && (
          <button type="button" onClick={() => onChange(null)}>
            Clear the spot
          </button>
        )}
      </div>
    </>
  )
}

function ClickHandler({ onPick }: { onPick: (spot: Spot) => void }) {
  useMapEvents({
    click(event) {
      // wrap() keeps the longitude between -180 and 180 when the map was dragged around the world
      const { lat, lng } = event.latlng.wrap()
      onPick({ latitude: lat, longitude: lng })
    },
  })
  return null
}

// Moves the map to a place that the search found
function MoveTo({ place }: { place: Spot | null }) {
  const map = useMap()
  useEffect(() => {
    if (place) map.setView(toLatLng(place), 13)
  }, [map, place])
  return null
}
