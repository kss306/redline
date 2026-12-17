import type {
  AiHealthResponse,
  DecideRequest,
  DecideResponse,
  StartTestRunRequest,
  TestRunResponse,
} from "../types/api"

const BASE_URL = "/api"

export async function fetchAiStatus(): Promise<AiHealthResponse> {
  const response = await fetch(`${BASE_URL}/status`)
  if (!response.ok) {
    throw new Error(`Status check failed: ${response.status}`)
  }
  return await response.json() as AiHealthResponse
}

export async function postDecide(request: DecideRequest): Promise<DecideResponse> {
  const response = await fetch(`${BASE_URL}/decide`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(request),
  })
  if (!response.ok) {
    const errorText = await response.text()
    let message = `Anfrage fehlgeschlagen (${response.status})`
    try {
      const errorJson = JSON.parse(errorText) as { message?: string }
      if (errorJson.message !== undefined) message = errorJson.message
    } catch { /* kein valides json */ }
    throw new Error(message)
  }
  return await response.json() as DecideResponse
}

export async function startTestRun(request: StartTestRunRequest): Promise<TestRunResponse> {
  const response = await fetch(`${BASE_URL}/testrun`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(request),
  })
  if (!response.ok) {
    const errorText = await response.text()
    let message = `Load Test fehlgeschlagen (${response.status})`
    try {
      const errorJson = JSON.parse(errorText) as { message?: string }
      if (errorJson.message !== undefined) message = errorJson.message
    } catch { /* kein valides json */ }
    throw new Error(message)
  }
  return await response.json() as TestRunResponse
}

export async function getRecentTestRuns(): Promise<TestRunResponse[]> {
  const response = await fetch(`${BASE_URL}/testrun`)
  if (!response.ok) {
    throw new Error(`Test-Runs konnten nicht geladen werden: ${response.status}`)
  }
  return await response.json() as TestRunResponse[]
}

export async function getTestRunById(id: number): Promise<TestRunResponse> {
  const response = await fetch(`${BASE_URL}/testrun/${id}`)
  if (!response.ok) {
    throw new Error(`Test-Run nicht gefunden: ${id}`)
  }
  return await response.json() as TestRunResponse
}
