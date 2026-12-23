import { Link } from 'react-router'
import PageTitle from '../components/PageTitle'

export default function NotFoundPage() {
  return (
    <div className="empty">
      <PageTitle>Page not found</PageTitle>
      <Link to="/">Go to my trips</Link>
    </div>
  )
}
