import { divIcon } from 'leaflet'
import type { Spot } from './types'

// Where the map starts when there is no spot yet
export const DETROIT: Spot = { latitude: 42.33, longitude: -83.05 }

// A plain dot, drawn with CSS
export const spotIcon = divIcon({ className: 'spot-dot', iconSize: [24, 24] })

export function describeSpot(spot: Spot) {
  return `Spot: ${spot.latitude.toFixed(5)}, ${spot.longitude.toFixed(5)}`
}

// Leaflet wants a spot as [latitude, longitude]
export function toLatLng(spot: Spot): [number, number] {
  return [spot.latitude, spot.longitude]
}
