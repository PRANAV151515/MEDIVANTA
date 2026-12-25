import type { LoginResponse, User } from './types'

const BASE_URL = (import.meta.env.VITE_API_URL as string | undefined) ?? 'http://localhost:8080'
const TOKEN_KEY = 'medivanta-token'

export const tokenStore = {
  get(): string | null {
    try {
      return sessionStorage.getItem(TOKEN_KEY)
    } catch {
      return null
    }
  },
  set(token: string): void {
    try {
      sessionStorage.setItem(TOKEN_KEY, token)
    } catch {
      /* storage unavailable, user will have to log in again after a reload */
    }
  },
  clear(): void {
    try {
      sessionStorage.removeItem(TOKEN_KEY)
    } catch {
      /* nothing to clear */
    }
  },
}

export class ApiError extends Error {
  status: number
  retryAfterSeconds: number | null

  constructor(status: number, message: string, retryAfterSeconds: number | null = null) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.retryAfterSeconds = retryAfterSeconds
  }
}

function friendlyMessage(status: number): string {
  switch (status) {
    case 400:
      return 'Some of the values are not valid. Please check them and try again.'
    case 401:
      return 'Your session has expired or the credentials are wrong.'
    case 403:
      return 'You do not have permission to do this.'
    case 404:
      return 'The requested item was not found.'
    case 409:
      return 'This conflicts with existing data, for example the time is already taken.'
    case 429:
      return 'Too many requests. Please wait a little and try again.'
    case 502:
    case 503:
      return 'A required service is not available right now. Please try again later.'
    default:
      return 'Something went wrong. Please try again.'
  }
}

function toApiError(response: Response): ApiError {
  const header = response.headers.get('Retry-After')
  const retry = header && /^\d+$/.test(header) ? Number(header) : null
  return new ApiError(response.status, friendlyMessage(response.status), retry)
}

let onUnauthorized: (() => void) | null = null

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  onUnauthorized = handler
}

type RequestOptions = {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
  formData?: FormData
  auth?: boolean
}

export async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = 'GET', body, formData, auth = true } = options

  const headers: Record<string, string> = {}
  if (auth) {
    const token = tokenStore.get()
    if (token) headers.Authorization = `Bearer ${token}`
  }

  let payload: BodyInit | undefined
  if (formData) {
    payload = formData
  } else if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }

  let response: Response
  try {
    response = await fetch(`${BASE_URL}${path}`, { method, headers, body: payload })
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Please check that the backend is running.')
  }

  if (response.status === 401 && auth) {
    tokenStore.clear()
    onUnauthorized?.()
  }

  if (!response.ok) {
    throw toApiError(response)
  }

  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}

export function login(email: string, password: string): Promise<LoginResponse> {
  return request<LoginResponse>('/api/auth/login', {
    method: 'POST',
    body: { email, password },
    auth: false,
  })
}

export function register(fullName: string, email: string, password: string): Promise<User> {
  return request<User>('/api/auth/register', {
    method: 'POST',
    body: { fullName, email, password },
    auth: false,
  })
}