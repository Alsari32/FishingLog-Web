import type { Species } from './species'

export interface Fish {
  species: Species
  weightLbs: number
  sizeInches: number
  bait: string
}

export interface Spot {
  latitude: number
  longitude: number
}

// What the user sends to add or edit a trip
export interface TripInput {
  location: string
  date: string // like 2026-12-23
  fish: Fish[]
  spot: Spot | null
}

// What the backend sends back. The backend picks the id
export interface Trip extends TripInput {
  id: number
}
