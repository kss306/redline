import { useState } from 'react'
import type { StartTestRunRequest, TestRunResponse } from '../../../shared/types/api'
import { startTestRun } from '../../../shared/api/client'

interface UseLoadTestReturn {
  loading: boolean
  error: string | null
  result: TestRunResponse | null
  submitTestRun: (request: StartTestRunRequest) => Promise<TestRunResponse | null>
}

export function useLoadTest(): UseLoadTestReturn {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [result, setResult] = useState<TestRunResponse | null>(null)

  async function submitTestRun(request: StartTestRunRequest): Promise<TestRunResponse | null> {
    setLoading(true)
    setError(null)
    try {
      const response = await startTestRun(request)
      setResult(response)
      return response
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unbekannter Fehler')
      return null
    } finally {
      setLoading(false)
    }
  }

  return { loading, error, result, submitTestRun }
}
