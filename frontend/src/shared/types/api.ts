import type {LayaAnswerResult, LayaQuestion} from "./laya"

// --- Laya ---

export interface DecideRequest {
  state: string
  questions: Record<string, LayaQuestion>
}

export interface DecideResponse {
  answers: Record<string, LayaAnswerResult>
  modelUsed: string
}

export interface AiHealthResponse {
  status: string
  model_loaded: boolean
  version: string
}

// --- Load Test ---

export type TestRunStatus = 'RUNNING' | 'COMPLETED' | 'FAILED'

export interface StartTestRunRequest {
  tenantSlug: string
  sessionCount: number
  concurrency: number
}

export interface TestRunResponse {
  testRunId: number
  tenantSlug: string
  status: TestRunStatus
  requestedSessions: number
  concurrency: number
  successCount: number
  errorCount: number
  durationMs: number | null
  throughputPerSecond: number | null
  startedAt: string
  completedAt: string | null
}

// --- Sessions ---

export type SessionStatus = 'ACTIVE' | 'CLOSED' | 'EXPIRED'

export interface SessionStatusResponse {
  sessionId: number
  sessionToken: string
  customerId: number
  tenantSlug: string
  status: SessionStatus
  connectedAt: string
  disconnectedAt: string | null
}