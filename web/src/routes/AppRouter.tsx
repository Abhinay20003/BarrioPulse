
import { BrowserRouter, Routes, Route } from 'react-router-dom'

import HomePage from '../pages/HomePage'
import LoginPage from '../pages/auth/LoginPage'
import RegisterPage from '../pages/auth/RegisterPage'
import DashboardPage from '../pages/dashboard/DashboardPage'
import CreateOfferingPage from '../pages/offerings/CreateOfferingPage'
import MyOfferingsPage from '../pages/offerings/MyOfferingsPage'

import ProtectedRoute from '../components/ProtectedRoute'
import AppLayout from '../components/layout/AppLayout'
import EditOfferingPage from '../pages/offerings/EditOfferingPage'

function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Public routes */}
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* Protected application routes */}
        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            <Route
              path="/dashboard"
              element={<DashboardPage />}
            />

            <Route
              path="/dashboard/offerings"
              element={<MyOfferingsPage />}
            />
<Route
  path="/dashboard/offerings/:id/edit"
  element={<EditOfferingPage />}
/>
            <Route
              path="/dashboard/offerings/create"
              element={<CreateOfferingPage />}
            />
          </Route>
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default AppRouter
