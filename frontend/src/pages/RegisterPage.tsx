import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { AuthLayout } from '../components/AuthLayout'
import { Alert, Button, TextField } from '../components/ui'
import { ApiError, register } from '../lib/api'
import { homePathFor } from '../lib/paths'

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

type Errors = {
  fullName?: string
  email?: string
  password?: string
  confirm?: string
}

function validate(fullName: string, email: string, password: string, confirm: string): Errors {
  const errors: Errors = {}
  if (!fullName.trim()) errors.fullName = 'Please enter your full name.'
  if (!EMAIL_PATTERN.test(email.trim())) errors.email = 'Please enter a valid email address.'
  if (password.length < 8) errors.password = 'Password must be at least 8 characters.'
  if (confirm !== password) errors.confirm = 'Passwords do not match.'
  return errors
}

function describeRegisterError(error: unknown): string {
  if (error instanceof ApiError) {
    if (error.status === 409) return 'This email is already registered. Try signing in instead.'
    if (error.status === 429) return 'Too many sign-ups from this network. Please try again later.'
    return error.message
  }
  return 'Something went wrong. Please try again.'
}

export function RegisterPage() {
  const { user, loading, signIn } = useAuth()
  const navigate = useNavigate()
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [errors, setErrors] = useState<Errors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  if (!loading && user) {
    return <Navigate to={homePathFor(user.role)} replace />
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()

    const found = validate(fullName, email, password, confirm)
    setErrors(found)
    setFormError(null)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)

    try {
      await register(fullName.trim(), email.trim(), password)
    } catch (e) {
      setFormError(describeRegisterError(e))
      setSubmitting(false)
      return
    }

    try {
      const signedIn = await signIn(email.trim(), password)
      navigate(homePathFor(signedIn.role), { replace: true })
    } catch {
      navigate('/login', { replace: true })
    }
  }

  return (
    <AuthLayout
      title="Create your account"
      subtitle="Patients can register here. Doctor accounts are created by an administrator."
      footer={
        <>
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-brand hover:underline">
            Sign in
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} noValidate className="space-y-4">
        {formError && <Alert tone="error">{formError}</Alert>}
        <TextField
          label="Full name"
          autoComplete="name"
          value={fullName}
          onChange={(e) => setFullName(e.target.value)}
          error={errors.fullName}
        />
        <TextField
          label="Email"
          type="email"
          autoComplete="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="you@example.com"
          error={errors.email}
        />
        <TextField
          label="Password"
          type="password"
          autoComplete="new-password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          hint="At least 8 characters"
          error={errors.password}
        />
        <TextField
          label="Confirm password"
          type="password"
          autoComplete="new-password"
          value={confirm}
          onChange={(e) => setConfirm(e.target.value)}
          error={errors.confirm}
        />
        <Button type="submit" loading={submitting} className="w-full">
          Create account
        </Button>
      </form>
    </AuthLayout>
  )
}