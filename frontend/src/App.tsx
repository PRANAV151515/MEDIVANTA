import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './auth/useAuth'
import { AppShell } from './components/AppShell'
import { FullPageSpinner } from './components/FullPageSpinner'
import { homePathFor } from './lib/paths'
import type { Role } from './lib/types'
import { DashboardHome } from './pages/DashboardHome'
import { LoginPage } from './pages/LoginPage'
import { NotFoundPage } from './pages/NotFoundPage'
import { RegisterPage } from './pages/RegisterPage'

function RoleLayout({ role }: { role: Role }) {
  const { user, loading } = useAuth()

  if (loading) return <FullPageSpinner />
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== role) return <Navigate to={homePathFor(user.role)} replace />

  return <AppShell />
}

function HomeRedirect() {
  const { user, loading } = useAuth()

  if (loading) return <FullPageSpinner />
  return <Navigate to={user ? homePathFor(user.role) : '/login'} replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route element={<RoleLayout role="PATIENT" />}>
        <Route path="/patient" element={<DashboardHome />} />
      </Route>
      <Route element={<RoleLayout role="DOCTOR" />}>
        <Route path="/doctor" element={<DashboardHome />} />
      </Route>
      <Route element={<RoleLayout role="ADMIN" />}>
        <Route path="/admin" element={<DashboardHome />} />
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}