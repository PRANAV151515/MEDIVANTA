import { cn } from '../lib/cn'

export function Logo({ onBrand = false }: { onBrand?: boolean }) {
  return (
    <div className="flex items-center gap-3">
      <span
        className={cn(
          'flex h-9 w-9 items-center justify-center rounded-xl text-sm font-bold',
          onBrand ? 'bg-on-brand text-brand' : 'bg-brand text-on-brand',
        )}
      >
        M
      </span>
      <span className="text-lg font-semibold tracking-tight">MEDIVANTA</span>
    </div>
  )
}