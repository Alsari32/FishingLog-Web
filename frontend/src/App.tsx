import { Route, Routes } from 'react-router'
import NavBar from './components/NavBar'
import NotFoundPage from './pages/NotFoundPage'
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
          <Route path="/" element={<TripsPage />} />
          <Route path="/trips/new" element={<TripFormPage key="new" />} />
          <Route path="/trips/:id/edit" element={<TripFormPage key="edit" />} />
          <Route path="/trips/:id" element={<TripDetailPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  )
}
