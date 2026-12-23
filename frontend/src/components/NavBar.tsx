import { useState } from 'react'
import { Link, NavLink } from 'react-router'
import { useAuth } from '../AuthContext'

export default function NavBar() {
  const { account, logOut } = useAuth()
  const [error, setError] = useState('')

  function handleLogOut() {
    setError('')
    logOut().catch((e: Error) => setError(e.message))
  }

  return (
    <header className="nav">
      <Link to="/" className="brand">
        FishingLog
      </Link>
      {account && (
        <>
          <nav aria-label="Main menu">
            <NavLink to="/trips/new">Add a trip</NavLink>
            <NavLink to="/stats">Stats</NavLink>
            <NavLink to="/" end>
              My trips
            </NavLink>
          </nav>
          <div className="nav-account">
            {error && <span role="alert">{error}</span>}
            <NavLink to="/account" aria-label={`My account, ${account.email}`}>
              {account.email}
            </NavLink>
            <button onClick={handleLogOut}>Log out</button>
          </div>
        </>
      )}
    </header>
  )
}
