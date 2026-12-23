import { Route, Routes } from 'react-router'
import NavBar from './components/NavBar'
import RequireLogin from './components/RequireLogin'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import RegisterPage from './pages/RegisterPage'
import TripDetailPage from './pages/TripDetailPage'
import TripFormPage from './pages/TripFormPage'
import TripsPage from './pages/TripsPage'

// Matches each address to its page
export default function App() {
  return (
    <>
      <NavBar />
      <main>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          {/* Everything in here needs a login */}
          <Route element={<RequireLogin />}>
            <Route path="/" element={<TripsPage />} />
            <Route path="/trips/new" element={<TripFormPage key="new" />} />
            <Route path="/trips/:id/edit" element={<TripFormPage key="edit" />} />
            <Route path="/trips/:id" element={<TripDetailPage />} />
          </Route>

          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  )
}
