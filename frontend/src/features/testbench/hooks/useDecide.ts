import {useState} from "react"
import {postDecide} from "../../../shared/api/client"
import type {DecideRequest, DecideResponse} from "../../../shared/types/api"

interface UseDecideResult {
  result: DecideResponse | null
  isLoading: boolean
  error: string | null
  submit: (request: DecideRequest) => Promise<void>
}

export function useDecide(): UseDecideResult {
  const [result, setResult] = useState<DecideResponse | null>(null)
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)

  const submit = async (request: DecideRequest): Promise<void> => {
    setIsLoading(true)
    setError(null)
    setResult(null)

    try {
      const response = await postDecide(request)
      setResult(response)
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unbekannter Fehler")
    } finally {
      setIsLoading(false)
    }
  }

  return {result, isLoading, error, submit}
}