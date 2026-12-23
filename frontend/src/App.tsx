import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router'
import Footer from './components/Footer'
import Loading from './components/Loading'
import NavBar from './components/NavBar'
import RequireLogin from './components/RequireLogin'
import AccountPage from './pages/AccountPage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import PrivacyPage from './pages/PrivacyPage'
import RegisterPage from './pages/RegisterPage'
import TermsPage from './pages/TermsPage'
import TripDetailPage from './pages/TripDetailPage'
import TripFormPage from './pages/TripFormPage'
import TripsPage from './pages/TripsPage'

// The chart code is big, so it only loads when someone opens the stats page
const StatsPage = lazy(() => import('./pages/StatsPage'))

// Matches each address to its page
export default function App() {
  return (
    <>
      {/* Only shows when someone reaches it with the Tab key */}
      <a href="#main" className="skip-link">
        Skip to the page
      </a>
      <NavBar />
      <main id="main" tabIndex={-1}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          <Route path="/privacy" element={<PrivacyPage />} />
          <Route path="/terms" element={<TermsPage />} />

          {/* Everything in here needs a login */}
          <Route element={<RequireLogin />}>
            <Route path="/" element={<TripsPage />} />
            <Route
              path="/stats"
              element={
                <Suspense fallback={<Loading what="your stats" />}>
                  <StatsPage />
                </Suspense>
              }
            />
            <Route path="/trips/new" element={<TripFormPage key="new" />} />
            <Route path="/trips/:id/edit" element={<TripFormPage key="edit" />} />
            <Route path="/account" element={<AccountPage />} />
            <Route path="/trips/:id" element={<TripDetailPage />} />
          </Route>

          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </main>
      <Footer />
    </>
  )
}
