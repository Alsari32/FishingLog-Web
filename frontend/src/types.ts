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

export interface Account {
  id: number
  email: string
}

// What the backend sends back
export interface Trip {
  id: number
  location: string
  date: string // like 2026-12-23
  fish: Fish[]
  spot: Spot | null
  notes: string
}

// What the form sends. There is no id, because the backend picks it.
// The species can still be empty, and then the backend answers with "Select a species"
export interface TripInput {
  location: string
  date: string
  fish: (Omit<Fish, 'species'> & { species: Species | null })[]
  spot: Spot | null
  notes: string
}

export interface SpeciesCount {
  species: Species
  count: number
}

export interface BiggestFish {
  species: Species
  weightLbs: number
  sizeInches: number
  tripId: number
  location: string
  date: string
}

export interface Stats {
  totalTrips: number
  totalFish: number
  bestLocation: string | null // null until the first fish is caught
  bestBait: string | null
  biggestFish: BiggestFish | null
  fishBySpecies: SpeciesCount[]
}
