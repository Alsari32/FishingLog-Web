import { createContext, type ReactNode, useContext, useEffect, useState } from 'react'
import * as api from './api'
import type { Account } from './types'

interface Auth {
  account: Account | null
  logIn: (email: string, password: string) => Promise<void>
  register: (email: string, password: string) => Promise<void>
  logOut: () => Promise<void>
  deleteAccount: (password: string) => Promise<void>
}

const AuthContext = createContext<Auth | null>(null)

// Remembers who is logged in and shares it with every page
export function AuthProvider({ children }: { children: ReactNode }) {
  const [account, setAccount] = useState<Account | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // The login cookie may still work from last time, so ask the backend who this is
  useEffect(() => {
    api
      .getAccount()
      .then(setAccount)
      .catch((e: api.ApiError) => {
        if (e.status !== 401) setError(e.message) // 401 just means nobody is logged in
      })
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    const forget = () => setAccount(null)
    window.addEventListener('logged-out', forget)
    return () => window.removeEventListener('logged-out', forget)
  }, [])

  async function logIn(email: string, password: string) {
    await api.logIn(email, password)
    setAccount(await api.getAccount())
  }

  async function register(email: string, password: string) {
    await api.register(email, password)
    await logIn(email, password)
  }

  async function logOut() {
    await api.logOut()
    setAccount(null)
  }

  async function deleteAccount(password: string) {
    await api.deleteAccount(password)
    setAccount(null)
  }

  if (loading) {
    return (
      <p className="empty" role="status">
        Loading… The first visit can take a minute or two.
      </p>
    )
  }
  if (error) {
    return (
      <div className="empty">
        <p>{error}</p>
        <button onClick={() => window.location.reload()}>Try again</button>
      </div>
    )
  }
  return (
    <AuthContext value={{ account, logIn, register, logOut, deleteAccount }}>
      {children}
    </AuthContext>
  )
}

// eslint-disable-next-line react/only-export-components
export function useAuth() {
  return useContext(AuthContext)!
}
