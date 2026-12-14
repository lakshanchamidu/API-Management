import { getAccessToken } from './auth'

export type ApiDefinition = {
  id: string
  name: string
  slug: string
  description: string | null
  targetUrl: string
  status: 'ACTIVE' | 'INACTIVE'
  createdAt: string
  updatedAt: string
}

export type UsageMetric = {
  metricDate: string
  requestPath: string
  httpMethod: string
  responseStatus: number
  requestCount: number
  totalDurationMs: number
}

export type ApiKey = {
  id: string
  apiId: string
  keyPrefix: string
  createdAt: string
  expiresAt: string | null
  revokedAt: string | null
}

export type CreatedApiKey = ApiKey & { apiKey: string }

export type UserProfile = {
  id: string
  email: string
  displayName: string
  role: string
  createdAt: string
}

export type AuditLog = {
  id: string
  actorId: string | null
  eventType: string
  httpMethod: string
  requestPath: string
  responseStatus: number
  clientIp: string | null
  durationMs: number
  createdAt: string
}

async function request<T>(path: string): Promise<T> {
  const token = getAccessToken()
  const response = await fetch(path, { headers: { Authorization: `Bearer ${token}` } })
  if (response.status === 401) throw new Error('Your session has expired')
  if (!response.ok) throw new Error('Unable to load platform data')
  return response.json() as Promise<T>
}

export const fetchApis = () => request<ApiDefinition[]>('/api/v1/apis')
export const fetchUsage = () => request<UsageMetric[]>('/api/v1/analytics/usage')
export const fetchProfile = () => request<UserProfile>('/api/v1/users/me')
export const fetchAuditLogs = () => request<AuditLog[]>('/api/v1/audit-logs')

export const fetchApiKeys = (slug: string) => request<ApiKey[]>(`/api/v1/apis/${encodeURIComponent(slug)}/keys`)

async function mutate<T>(path: string, method: string, body?: unknown): Promise<T> {
  const response = await fetch(path, {
    method,
    headers: { ...(body ? { 'Content-Type': 'application/json' } : {}), Authorization: `Bearer ${getAccessToken()}` },
    ...(body ? { body: JSON.stringify(body) } : {}),
  })
  if (response.status === 401) throw new Error('Your session has expired')
  if (!response.ok) throw new Error(response.status === 409 ? 'An API with this slug already exists' : 'Unable to complete the request')
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export async function createApi(input: { name: string; slug: string; description: string; targetUrl: string }) {
  const response = await fetch('/api/v1/apis', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${getAccessToken()}` },
    body: JSON.stringify(input),
  })
  if (!response.ok) throw new Error(response.status === 409 ? 'An API with this slug already exists' : 'Unable to register API')
  return response.json() as Promise<ApiDefinition>
}

export const updateApi = (slug: string, input: { name: string; description: string; targetUrl: string; status: 'ACTIVE' | 'INACTIVE' }) => mutate<ApiDefinition>(`/api/v1/apis/${encodeURIComponent(slug)}`, 'PUT', input)
export const deleteApi = (slug: string) => mutate<void>(`/api/v1/apis/${encodeURIComponent(slug)}`, 'DELETE')
export const generateApiKey = (slug: string) => mutate<CreatedApiKey>(`/api/v1/apis/${encodeURIComponent(slug)}/keys`, 'POST')
export const rotateApiKey = (slug: string, keyId: string) => mutate<CreatedApiKey>(`/api/v1/apis/${encodeURIComponent(slug)}/keys/${keyId}/rotate`, 'POST')
export const revokeApiKey = (slug: string, keyId: string) => mutate<void>(`/api/v1/apis/${encodeURIComponent(slug)}/keys/${keyId}`, 'DELETE')
