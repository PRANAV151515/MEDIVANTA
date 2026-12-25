import { Activity, FileText, ShieldCheck } from 'lucide-react'
import type { ReactNode } from 'react'
import { Logo } from './Logo'
import { ThemeToggle } from './ThemeToggle'

const POINTS = [
  { icon: ShieldCheck, text: 'Role-based access and a full audit trail' },
  { icon: FileText, text: 'Lab reports explained in plain language' },
  { icon: Activity, text: 'Explainable research estimates, never a diagnosis' },
]

export function AuthLayout({
  title,
  subtitle,
  children,
  footer,
}: {
  title: string
  subtitle: string
  children: ReactNode
  footer?: ReactNode
}) {
  return (
    <div className="grid min-h-screen bg-bg text-fg lg:grid-cols-2">
      <aside className="hidden flex-col justify-between bg-brand p-12 text-on-brand lg:flex">
        <Logo onBrand />
        <div>
          <h2 className="max-w-md text-4xl font-semibold leading-tight">
            Your health records, explained clearly.
          </h2>
          <p className="mt-4 max-w-md text-lg opacity-90">
            One place for records, reports, appointments and research-grade risk estimates.
          </p>
          <ul className="mt-8 space-y-4">
            {POINTS.map(({ icon: Icon, text }) => (
              <li key={text} className="flex items-center gap-3">
                <Icon size={20} aria-hidden="true" />
                <span>{text}</span>
              </li>
            ))}
          </ul>
        </div>
        <p className="text-sm opacity-80">
          For research and education only. Not a medical diagnosis.
        </p>
      </aside>

      <div className="flex flex-col">
        <div className="flex justify-end p-4">
          <ThemeToggle />
        </div>
        <div className="flex flex-1 items-center justify-center px-6 pb-12">
          <div className="w-full max-w-md">
            <div className="mb-8 lg:hidden">
              <Logo />
            </div>
            <h1 className="text-2xl font-semibold tracking-tight">{title}</h1>
            <p className="mt-1 text-sm text-muted">{subtitle}</p>
            <div className="mt-6">{children}</div>
            {footer && <p className="mt-6 text-center text-sm text-muted">{footer}</p>}
          </div>
        </div>
      </div>
    </div>
  )
}