import { Link } from 'react-router'
import PageTitle from '../components/PageTitle'
import { CONTACT_URL } from '../contact'

export default function TermsPage() {
  return (
    <article className="card text-page">
      <PageTitle>Terms</PageTitle>
      <p className="muted">Last changed December 23, 2026</p>
      <p>
        FishingLog is a free personal project for keeping track of fishing trips. By making an
        account you agree to these terms.
      </p>

      <h2>Your account</h2>
      <ul>
        <li>You have to be at least 13.</li>
        <li>Keep your password to yourself, and use one that you don't use anywhere else.</li>
        <li>
          You can delete your account at any time on <Link to="/account">your account page</Link>.
        </li>
      </ul>

      <h2>Your trips</h2>
      <p>What you write stays yours. The site only saves it and shows it back to you.</p>

      <h2>Fair use</h2>
      <p>
        Don't try to break the site, get into other accounts, or send so many requests that it slows
        down for others. Accounts that do this can be removed.
      </p>

      <h2>Fishing rules and safety</h2>
      <p>
        The site doesn't know the fishing rules, closed seasons or private land. Check the rules and
        your license before you go. Don't use the maps to steer a boat or to judge if a place is
        safe.
      </p>

      <h2>No promises</h2>
      <p>
        The site comes as it is. It can have mistakes, be offline or stop, and data can get lost, so
        download a copy of what you want to keep. As far as the law allows, the person who runs the
        site isn't responsible for losses from using it. Rights that the law gives you stay in
        place.
      </p>

      <h2>Changes and questions</h2>
      <p>
        When these terms change, the date at the top changes too.{' '}
        <a href={CONTACT_URL}>Ask on GitHub</a> if something isn't clear.
      </p>
    </article>
  )
}
