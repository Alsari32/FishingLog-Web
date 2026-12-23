// Every call to the backend is in this file, so the pages never build addresses themselves
import type { Trip } from './types'

export class ApiError extends Error {
  status: number
  // One message for each wrong field, such as { location: "Location can't be empty" }
  fields: Record<string, string>

  constructor(status: number, message: string, fields: Record<string, string> = {}) {
    super(message)
    this.status = status
    this.fields = fields
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  let response: Response
  try {
    response = await fetch(`/api${path}`, options)
  } catch {
    throw new ApiError(0, "Can't reach the server. Check your connection and try again.")
  }

  // An error from the backend is JSON, but one from the server in between may not be
  const text = await response.text()
  let body = null
  try {
    body = text ? JSON.parse(text) : null
  } catch {
    // Handled below, because body is still null
  }

  if (!response.ok) {
    const message =
      body?.message ??
      (response.status === 404
        ? "We couldn't find that."
        : 'Something went wrong on the server. Try again in a minute.')
    throw new ApiError(response.status, message, body?.errors)
  }
  return body as T
}

export function getTrips() {
  return request<Trip[]>('/trips')
}

export function getTrip(id: string) {
  return request<Trip>(`/trips/${id}`)
}

export function deleteTrip(id: number) {
  return request<null>(`/trips/${id}`, { method: 'DELETE' })
}
