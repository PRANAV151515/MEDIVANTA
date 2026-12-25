import { useAuth } from '../auth/useAuth'
import { Alert, Card } from '../components/ui'
import type { Role } from '../lib/types'

const COMING: Record<Role, string[]> = {
  PATIENT: [
    'Your profile and allergies',
    'Lab reports with plain-language explanations',
    'Health trends over time',
    'Heart and diabetes research estimates with explanations',
    'Appointments, prescriptions and follow-ups',
  ],
  DOCTOR: [
    'Your patients and their records',
    'Prescriptions and follow-ups',
    'Research estimates, including the Parkinson\'s demo model',
    'Your appointment schedule',
  ],
  ADMIN: [
    'Hospital overview with privacy-protected counts',
    'Model performance for all three models',
    'Create doctors and assign patients',
    'Audit log',
  ],
}

export function DashboardHome() {
  const { user } = useAuth()
  if (!user) return null

  const firstName = user.fullName.split(' ')[0]

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Hello, {firstName}</h1>
        <p className="mt-1 text-sm text-muted">You are signed in as {user.email}.</p>
      </div>

      <Card title="Coming next" description="These screens are being built.">
        <ul className="list-inside list-disc space-y-1.5 text-sm text-fg">
          {COMING[user.role].map((item) => (
            <li key={item}>{item}</li>
          ))}
        </ul>
      </Card>

      <Alert tone="info">
        For research and education only. This is not a medical diagnosis. Please consult a doctor.
      </Alert>
    </div>
  )
}