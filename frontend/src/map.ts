import type { Spot } from './types'

// Where the map starts when there is no spot yet
export const DETROIT: Spot = { latitude: 42.33, longitude: -83.05 }

export const markerStyle = {
  radius: 10,
  pathOptions: { color: 'white', weight: 3, fillColor: '#b3261e', fillOpacity: 1 },
}

// Leaflet wants a spot as [latitude, longitude]
export function toLatLng(spot: Spot): [number, number] {
  return [spot.latitude, spot.longitude]
}
