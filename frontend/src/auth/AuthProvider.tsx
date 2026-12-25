import { useCallback, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { login, request, setUnauthorizedHandler, tokenStore } from '../lib/api'
import type { User } from '../lib/types'
import { AuthContext } from './context'
import type { AuthState } from './context'

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState<boolean>(() => tokenStore.get() !== null)

  useEffect(() => {
    setUnauthorizedHandler(() => setUser(null))
    return () => setUnauthorizedHandler(null)
  }, [])

  useEffect(() => {
    if (tokenStore.get() === null) return

    let cancelled = false
    request<User>('/api/users/me')
      .then((me) => {
        if (!cancelled) setUser(me)
      })
      .catch(() => {
        // A 401 clears the token inside request(). Other errors (for example the
        // backend being down) simply leave the visitor on the login page.
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [])

  const signIn = useCallback(async (email: string, password: string): Promise<User> => {
    const response = await login(email, password)
    tokenStore.set(response.token)
    setUser(response.user)
    return response.user
  }, [])

  const signOut = useCallback(() => {
    tokenStore.clear()
    setUser(null)
  }, [])

  const value = useMemo<AuthState>(
    () => ({ user, loading, signIn, signOut }),
    [user, loading, signIn, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}