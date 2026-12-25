import { ThemeToggle } from './components/ThemeToggle'
import { Alert, Badge, Button, Card, TextField } from './components/ui'

export default function App() {
  return (
    <div className="min-h-screen bg-bg text-fg">
      <header className="border-b border-line bg-surface">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand text-sm font-bold text-on-brand">
              M
            </span>
            <span className="text-lg font-semibold tracking-tight">MEDIVANTA</span>
          </div>
          <ThemeToggle />
        </div>
      </header>

      <main className="mx-auto grid max-w-5xl gap-6 px-6 py-8 md:grid-cols-2">
        <Card title="Buttons" description="Every variant and state.">
          <div className="flex flex-wrap gap-3">
            <Button>Primary</Button>
            <Button variant="secondary">Secondary</Button>
            <Button variant="ghost">Ghost</Button>
            <Button variant="danger">Danger</Button>
            <Button loading>Saving</Button>
            <Button disabled>Disabled</Button>
          </div>
        </Card>

        <Card title="Form fields" description="Normal, with an error, and with a hint.">
          <div className="space-y-4">
            <TextField label="Email" type="email" placeholder="you@example.com" />
            <TextField label="Password" type="password" error="Password must be at least 8 characters" />
            <TextField label="Phone" hint="Optional" />
          </div>
        </Card>

        <Card title="Status badges" description="Lab values and roles.">
          <div className="flex flex-wrap gap-2">
            <Badge tone="ok">Normal</Badge>
            <Badge tone="warn">Low</Badge>
            <Badge tone="bad">High</Badge>
            <Badge tone="brand">Doctor</Badge>
            <Badge>Patient</Badge>
          </div>
        </Card>

        <Card title="Messages" description="Feedback after an action.">
          <div className="space-y-3">
            <Alert tone="success">Appointment booked.</Alert>
            <Alert tone="warning">Your session will expire soon.</Alert>
            <Alert tone="error" title="Could not save">
              The doctor is not available at that time.
            </Alert>
          </div>
        </Card>

        <Card className="md:col-span-2" title="Research disclaimer" description="Shown next to every ML estimate.">
          <Alert tone="info">
            For research and education only. This is not a medical diagnosis. Please consult a doctor.
          </Alert>
        </Card>
      </main>
    </div>
  )
}