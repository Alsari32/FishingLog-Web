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
          <nav>
            <NavLink to="/" end>
              My trips
            </NavLink>
            <NavLink to="/stats">Stats</NavLink>
            <NavLink to="/trips/new">Add a trip</NavLink>
          </nav>
          <div className="nav-account">
            <span>{error || account.email}</span>
            <button onClick={handleLogOut}>Log out</button>
          </div>
        </>
      )}
    </header>
  )
}
