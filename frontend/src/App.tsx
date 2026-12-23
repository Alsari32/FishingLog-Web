import { Route, Routes } from 'react-router'
import NavBar from './components/NavBar'
import NotFoundPage from './pages/NotFoundPage'
import TripDetailPage from './pages/TripDetailPage'
import TripsPage from './pages/TripsPage'

// Matches each address to its page
export default function App() {
  return (
    <>
      <NavBar />
      <main>
        <Routes>
          <Route path="/" element={<TripsPage />} />
          <Route path="/trips/:id" element={<TripDetailPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
    </>
  )
}
