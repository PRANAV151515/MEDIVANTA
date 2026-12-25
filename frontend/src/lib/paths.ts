import type { Role } from './types'

const HOME: Record<Role, string> = {
  PATIENT: '/patient',
  DOCTOR: '/doctor',
  ADMIN: '/admin',
}

const LABEL: Record<Role, string> = {
  PATIENT: 'Patient',
  DOCTOR: 'Doctor',
  ADMIN: 'Admin',
}

export function homePathFor(role: Role): string {
  return HOME[role]
}

export function roleLabel(role: Role): string {
  return LABEL[role]
}