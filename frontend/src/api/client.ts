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

async function request<T>(path: string): Promise<T> {
  const token = getAccessToken()
  const response = await fetch(path, { headers: { Authorization: `Bearer ${token}` } })
  if (response.status === 401) throw new Error('Your session has expired')
  if (!response.ok) throw new Error('Unable to load platform data')
  return response.json() as Promise<T>
}

export const fetchApis = () => request<ApiDefinition[]>('/api/v1/apis')
export const fetchUsage = () => request<UsageMetric[]>('/api/v1/analytics/usage')
