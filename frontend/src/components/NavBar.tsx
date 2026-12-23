import { Link, NavLink } from 'react-router'

export default function NavBar() {
  return (
    <header className="nav">
      <Link to="/" className="brand">
        FishingLog
      </Link>
      <nav>
        <NavLink to="/" end>
          My trips
        </NavLink>
        <NavLink to="/trips/new">Add a trip</NavLink>
      </nav>
    </header>
  )
}
