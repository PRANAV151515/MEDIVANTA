import { LogOut } from 'lucide-react'
import { Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { roleLabel } from '../lib/paths'
import { Logo } from './Logo'
import { ThemeToggle } from './ThemeToggle'
import { Badge, Button } from './ui'

export function AppShell() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  function handleSignOut() {
    signOut()
    navigate('/login', { replace: true })
  }

  return (
    <div className="flex min-h-screen flex-col bg-bg text-fg">
      <header className="border-b border-line bg-surface">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-6 py-3">
          <Logo />
          <div className="flex items-center gap-3">
            {user && (
              <>
                <div className="hidden text-right sm:block">
                  <p className="text-sm font-medium leading-tight">{user.fullName}</p>
                  <p className="text-xs text-muted">{user.email}</p>
                </div>
                <Badge tone="brand">{roleLabel(user.role)}</Badge>
              </>
            )}
            <ThemeToggle />
            <Button variant="secondary" onClick={handleSignOut}>
              <LogOut size={16} aria-hidden="true" />
              <span className="hidden sm:inline">Sign out</span>
            </Button>
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-5xl flex-1 px-6 py-8">
        <Outlet />
      </main>

      <footer className="border-t border-line bg-surface py-4 text-center text-xs text-muted">
        For research and education only. Nothing here is a medical diagnosis.
      </footer>
    </div>
  )
}