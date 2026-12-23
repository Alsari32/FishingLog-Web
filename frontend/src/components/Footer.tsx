import { Link } from 'react-router'
import { CONTACT_URL } from '../contact'

export default function Footer() {
  return (
    <footer className="footer">
      <nav aria-label="About this site">
        <Link to="/privacy">Privacy</Link>
        <Link to="/terms">Terms</Link>
        {/* The build makes this file from the licenses of all the libraries */}
        <a href="/licenses.txt">Open source licenses</a>
        <a href={CONTACT_URL}>Report a problem</a>
      </nav>
    </footer>
  )
}
