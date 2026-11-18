import { api } from './client'
import type { ApiSuccess } from '@/types/api'

export type HealthStatus = 'UP' | 'DOWN'

export interface Health {
  status: HealthStatus
  db: HealthStatus
  redis: HealthStatus
}

export async function fetchHealth(): Promise<Health> {
  const { data } = await api.get<ApiSuccess<Health>>('/health')
  return data.data
}
