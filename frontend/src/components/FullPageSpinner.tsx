import { Spinner } from './ui'

export function FullPageSpinner() {
  return (
    <div className="flex min-h-screen items-center justify-center bg-bg text-brand">
      <Spinner size={32} />
    </div>
  )
}