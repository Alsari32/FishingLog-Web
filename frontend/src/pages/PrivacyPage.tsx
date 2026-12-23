import { Link } from 'react-router'
import PageTitle from '../components/PageTitle'
import { CONTACT_URL } from '../contact'

// Keep this true: when the site starts saving or sharing something new, change this page too
export default function PrivacyPage() {
  return (
    <article className="card text-page">
      <PageTitle>Privacy</PageTitle>
      <p className="muted">Last changed December 23, 2026</p>
      <p>
        FishingLog is a personal project, run by <a href="https://github.com/Alsari32">Alsari32</a>.
        It has no ads and no tracking, and your data is never sold.
      </p>

      <h2>What is saved</h2>
      <ul>
        <li>Your email, to log you in. You don't get any mail from this site.</li>
        <li>Your password, only in a scrambled form that can't be turned back.</li>
        <li>The trips you add: places, dates, spots on the map, fish and notes.</li>
        <li>Your logins, for up to two weeks after your last visit.</li>
      </ul>
      <p>
        Only you can see your trips on the site. The person who runs it can reach the database, but
        only looks there to fix a problem.
      </p>

      <h2>Your internet address</h2>
      <p>
        The server counts requests from each internet address, to stop attacks. It keeps the counts
        in memory and not in the database. The companies that host the site also keep technical logs
        with internet addresses for a while.
      </p>

      <h2>Cookies</h2>
      <p>
        There are two, and the site can't work without them. SESSION keeps you logged in, and
        XSRF-TOKEN stops other websites from acting as you.
      </p>

      <h2>Who else gets data</h2>
      <ul>
        <li>
          <a href="https://vercel.com/legal/privacy-policy">Vercel</a>,{' '}
          <a href="https://render.com/privacy">Render</a> and{' '}
          <a href="https://neon.com/privacy-guide">Neon</a> host the site and its database in the
          United States.
        </li>
        <li>
          <a href="https://osmfoundation.org/wiki/Privacy_Policy">OpenStreetMap</a> sends the map
          pictures straight to your browser, so it sees your internet address and which part of the
          map you look at. It also gets the place names you search for, but not who searched.
        </li>
      </ul>

      <h2>Your choices</h2>
      <p>
        On <Link to="/account">your account page</Link> you can download everything or delete your
        account. Deleting removes your data from the database right away. Copies can stay in the
        hosting company's backups for a short time. You can edit or delete single trips whenever you
        like.
      </p>
      <p>
        Your country or state may give you more rights, such as asking what is saved about you or
        complaining to a privacy authority.
      </p>

      <h2>Children</h2>
      <p>You have to be at least 13 to make an account.</p>

      <h2>Questions</h2>
      <p>
        <a href={CONTACT_URL}>Ask on GitHub</a>. Everyone can read what is written there, so leave
        out private details.
      </p>
    </article>
  )
}
