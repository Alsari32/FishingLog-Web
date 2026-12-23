import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from '../AuthContext'

// Sends visitors who aren't logged in to the login page, and remembers where they were going
export default function RequireLogin() {
  const { account } = useAuth()
  const { pathname } = useLocation()

  if (!account) {
    return <Navigate to="/login" replace state={{ from: pathname }} />
  }
  return <Outlet /> // the page they asked for
}
