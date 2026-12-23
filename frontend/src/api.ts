// Every call to the backend is in this file, so the pages never build addresses themselves
import type { Account, Spot, Stats, Trip, TripInput } from './types'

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

// The backend puts a secret value in the XSRF-TOKEN cookie, and wants it back with every change.
// Other websites can't read the cookie, so they can't send requests as this user
function readCsrfToken() {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie?.slice('XSRF-TOKEN='.length)
}

async function send(path: string, options: RequestInit) {
  const headers = new Headers(options.headers)
  if (options.method) {
    // Any answer from the backend brings the cookie, so ask for one if it's missing
    if (!readCsrfToken()) await fetch('/api/me')
    headers.set('X-XSRF-TOKEN', readCsrfToken() ?? '')
  }
  return fetch(`/api${path}`, { ...options, headers })
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  let response: Response
  try {
    response = await send(path, options)
  } catch {
    throw new ApiError(0, "Can't reach the server. Check your connection and try again.")
  }

  // The backend only sends JSON. Anything else comes from a server in between,
  // such as Render's "waking up" page when nobody used the site for a while
  const text = await response.text()
  let body = null
  try {
    body = text ? JSON.parse(text) : null
  } catch {
    throw new ApiError(503, 'The server is waking up. Try again in a minute.')
  }

  if (!response.ok) {
    // Tells AuthContext that the login ran out
    if (response.status === 401) window.dispatchEvent(new Event('logged-out'))

    const message =
      body?.message ??
      (response.status === 404
        ? "We couldn't find that."
        : 'Something went wrong on the server. Try again in a minute.')
    throw new ApiError(response.status, message, body?.errors)
  }
  return body as T
}

function sendJson<T>(method: string, path: string, body: unknown) {
  return request<T>(path, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

export function getAccount() {
  return request<Account>('/me')
}

export function register(email: string, password: string) {
  return sendJson<Account>('POST', '/register', { email, password })
}

export function logIn(email: string, password: string) {
  // Spring Security reads a login as form fields, not JSON
  return request<null>('/login', { method: 'POST', body: new URLSearchParams({ email, password }) })
}

export function changePassword(currentPassword: string, newPassword: string) {
  return sendJson<null>('POST', '/me/password', { currentPassword, newPassword })
}

export function deleteAccount(password: string) {
  return sendJson<null>('POST', '/me/delete', { password })
}

export function logOut() {
  return request<null>('/logout', { method: 'POST' })
}

export function getTrips() {
  return request<Trip[]>('/trips')
}

export function getTrip(id: string) {
  return request<Trip>(`/trips/${id}`)
}

export function addTrip(trip: TripInput) {
  return sendJson<Trip>('POST', '/trips', trip)
}

export function updateTrip(id: string, trip: TripInput) {
  return sendJson<Trip>('PUT', `/trips/${id}`, trip)
}

export function deleteTrip(id: number) {
  return request<null>(`/trips/${id}`, { method: 'DELETE' })
}

export function searchPlace(name: string) {
  return request<Spot>(`/places?query=${encodeURIComponent(name)}`)
}

export function getStats() {
  return request<Stats>('/stats')
}
