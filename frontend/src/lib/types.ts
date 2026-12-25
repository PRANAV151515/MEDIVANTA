export type Role = 'PATIENT' | 'DOCTOR' | 'ADMIN'

export type User = {
  id: string
  fullName: string
  email: string
  role: Role
}

export type LoginResponse = {
  token: string
  tokenType: string
  user: User
}