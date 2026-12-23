import { MapContainer, Marker, Popup } from 'react-leaflet'
import { Link } from 'react-router'
import { formatDate } from '../format'
import { spotIcon, toLatLng } from '../map'
import type { Spot, Trip } from '../types'
import MapTiles from './MapTiles'

interface Place {
  spot: Spot
  trips: Trip[]
}

interface Props {
  trips: Trip[]
}

// A dot for every place that was fished. Clicking one lists its trips.
// The dots can also be reached with Tab and opened with Enter
export default function TripsMap({ trips }: Props) {
  const places = groupBySpot(trips)
  if (places.length === 0) {
    return <p className="muted">Mark a spot on a trip and it shows up here.</p>
  }

  return (
    <MapContainer
      bounds={places.map((place) => toLatLng(place.spot))}
      boundsOptions={{ padding: [40, 40], maxZoom: 13 }}
      scrollWheelZoom={false}
      className="map"
    >
      <MapTiles />
      {places.map(({ spot, trips }) => (
        <Marker
          key={toLatLng(spot).join()}
          position={toLatLng(spot)}
          icon={spotIcon}
          title={trips.map((trip) => trip.location).join(', ')}
        >
          <Popup>
            <ul className="popup-trips">
              {trips.map((trip) => (
                <li key={trip.id}>
                  <Link to={`/trips/${trip.id}`}>{trip.location}</Link>, {formatDate(trip.date)}
                </li>
              ))}
            </ul>
          </Popup>
        </Marker>
      ))}
    </MapContainer>
  )
}

// Trips with the exact same spot share a dot, or one would hide the other
function groupBySpot(trips: Trip[]) {
  const places = new Map<string, Place>()
  for (const trip of trips) {
    if (!trip.spot) continue
    const key = toLatLng(trip.spot).join()
    const place = places.get(key)
    if (place) place.trips.push(trip)
    else places.set(key, { spot: trip.spot, trips: [trip] })
  }
  return [...places.values()]
}
