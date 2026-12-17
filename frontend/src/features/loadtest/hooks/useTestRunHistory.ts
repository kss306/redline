import { useCallback, useEffect, useState } from 'react'
import type { TestRunResponse } from '../../../shared/types/api'
import { getRecentTestRuns, getTestRunById } from '../../../shared/api/client'

interface UseTestRunHistoryReturn {
  runs: TestRunResponse[]
  selectedRun: TestRunResponse | null
  loadingHistory: boolean
  loadingDetail: boolean
  selectRun: (id: number) => Promise<void>
  setSelectedRun: (run: TestRunResponse) => void
  refresh: () => Promise<void>
}

export function useTestRunHistory(): UseTestRunHistoryReturn {
  const [runs, setRuns] = useState<TestRunResponse[]>([])
  const [selectedRun, setSelectedRun] = useState<TestRunResponse | null>(null)
  const [loadingHistory, setLoadingHistory] = useState(false)
  const [loadingDetail, setLoadingDetail] = useState(false)

  const refresh = useCallback(async (): Promise<void> => {
    setLoadingHistory(true)
    try {
      const data = await getRecentTestRuns()
      setRuns(data)
    } catch {
      // silent — history is non-critical
    } finally {
      setLoadingHistory(false)
    }
  }, [])

  const selectRun = useCallback(async (id: number): Promise<void> => {
    setLoadingDetail(true)
    try {
      const detail = await getTestRunById(id)
      setSelectedRun(detail)
    } finally {
      setLoadingDetail(false)
    }
  }, [])

  useEffect(() => {
    let cancelled = false
    async function load(): Promise<void> {
      setLoadingHistory(true)
      try {
        const data = await getRecentTestRuns()
        if (!cancelled) setRuns(data)
      } catch { /* silent */ }
      finally {
        if (!cancelled) setLoadingHistory(false)
      }
    }
    void load()
    return () => { cancelled = true }
  }, [])

  return { runs, selectedRun, loadingHistory, loadingDetail, selectRun, setSelectedRun, refresh }
}
