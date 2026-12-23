import { DomEvent } from 'leaflet'
import { type KeyboardEvent, useEffect, useRef, useState } from 'react'
import { MapContainer, Marker, useMap, useMapEvents } from 'react-leaflet'
import { searchPlace } from '../api'
import { describeSpot, DETROIT, spotIcon, toLatLng } from '../map'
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
        {spot && (
          <Marker position={toLatLng(spot)} icon={spotIcon} interactive={false} keyboard={false} />
        )}
        <CenterButton onPick={onChange} />
      </MapContainer>

      <div className="spot-status">
        <span className="muted" role="status">
          {spot ? describeSpot(spot) : 'Click the map to mark where you fished, or skip this.'}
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

// For people who don't use a mouse: the arrow keys move the map, and this marks its middle
function CenterButton({ onPick }: { onPick: (spot: Spot) => void }) {
  const map = useMap()
  const button = useRef<HTMLButtonElement>(null)

  // Otherwise the map would also see a click on the button as a click on the map
  useEffect(() => {
    if (button.current) DomEvent.disableClickPropagation(button.current)
  }, [])

  function markCenter() {
    const { lat, lng } = map.getCenter().wrap()
    onPick({ latitude: lat, longitude: lng })
  }

  return (
    <button type="button" ref={button} className="map-center-button" onClick={markCenter}>
      Mark the middle of the map
    </button>
  )
}

// Moves the map to a place that the search found
function MoveTo({ place }: { place: Spot | null }) {
  const map = useMap()
  useEffect(() => {
    if (place) map.setView(toLatLng(place), 13)
  }, [map, place])
  return null
}
