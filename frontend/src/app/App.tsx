import { Navigate, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import { useCallback, useState } from 'react'
import { AuthProvider } from '../features/auth/AuthContext'
import { useAuth } from '../features/auth/authContextValue'
import { LoginPage } from '../features/auth/LoginPage'
import { ChangePasswordPanel } from '../features/auth/ChangePasswordPanel'
import { ProtectedRoute } from '../features/auth/ProtectedRoute'
import { EventsHome } from '../features/events/EventsHome'
import { ProposalWorkspace } from '../features/proposals/ProposalWorkspace'
import { CommitteeTaskWorkspace } from '../features/committee/CommitteeTaskWorkspace'
import { AttendanceWorkspace } from '../features/attendance/AttendanceWorkspace'
import { PublicCheckInPage } from '../features/public-check-in/PublicCheckInPage'
import { InventoryWorkspace } from '../features/inventory/InventoryWorkspace'
import { ReportsWorkspace } from '../features/reports/ReportsWorkspace'
import { AdministrationWorkspace } from '../features/administration/AdministrationWorkspace'
import { AppShell } from './layout/AppShell'

const navigation = [
  { label: 'Dashboard', to: '/' },
  { label: 'Proposals', to: '/proposals' },
  { label: 'Committee', to: '/committee' },
  { label: 'Attendance', to: '/attendance' },
  { label: 'Inventory', to: '/inventory' },
  { label: 'Reports', to: '/reports' },
]

function Dashboard() {
  const { user, state, changePassword, logout } = useAuth()
  const [eventName, setEventName] = useState<string | null>(null)
  const updateEventName = useCallback((name: string | null) => setEventName(name), [])
  const location = useLocation()
  const navigate = useNavigate()
  const visibleNavigation = user?.roles.includes('SYSTEM_ADMIN')
    ? [...navigation, { label: 'Administration', to: '/administration' }]
    : navigation
  return (
    <ProtectedRoute state={state}>
      <AppShell
        currentEventName={eventName}
        navigation={visibleNavigation}
        account={user ? { displayName: user.displayName, email: user.email } : null}
        onLogout={async () => { await logout(); navigate('/login', { replace: true }) }}
      >
        {user?.forcePasswordChange ? <ChangePasswordPanel onChangePassword={changePassword} /> :
        <>
        {location.pathname.startsWith('/proposals') ? <ProposalWorkspace onScopeChange={updateEventName} />
          : location.pathname.startsWith('/committee') ? <CommitteeTaskWorkspace onScopeChange={updateEventName} />
          : location.pathname.startsWith('/attendance') ? <AttendanceWorkspace onScopeChange={updateEventName} />
          : location.pathname.startsWith('/inventory') ? <InventoryWorkspace onScopeChange={updateEventName} />
          : location.pathname.startsWith('/reports') ? <ReportsWorkspace onScopeChange={updateEventName} />
          : location.pathname.startsWith('/administration') ? <AdministrationWorkspace />
          : <EventsHome onScopeChange={updateEventName} />}
        </>}
      </AppShell>
    </ProtectedRoute>
  )
}

function LoginRoute() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  if (user) return <Navigate to="/" replace />
  return <LoginPage onLogin={async (email, password) => { await login(email, password); navigate('/') }} />
}

export function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/check-in/:token" element={<PublicCheckInPage />} />
        <Route path="/login" element={<LoginRoute />} />
        <Route path="*" element={<Dashboard />} />
      </Routes>
    </AuthProvider>
  )
}
