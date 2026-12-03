import {useEffect, useState} from "react"
import {fetchAiStatus} from "../api/client"
import type {AiHealthResponse} from "../types/api"

export type AiConnectionStatus = "loading" | "ok" | "degraded" | "error"

interface UseAiStatusResult {
  connectionStatus: AiConnectionStatus
  health: AiHealthResponse | null
}

export function useAiStatus(): UseAiStatusResult {
  const [connectionStatus, setConnectionStatus] = useState<AiConnectionStatus>("loading")
  const [health, setHealth] = useState<AiHealthResponse | null>(null)

  useEffect(() => {
    const checkHealth = async (): Promise<void> => {
      try {
        const h = await fetchAiStatus()
        setHealth(h)
        setConnectionStatus(h.status === "ok" && h.model_loaded ? "ok" : "degraded")
      } catch {
        setHealth(null)
        setConnectionStatus("error")
      }
    }

    void checkHealth()
    const interval = setInterval(() => void checkHealth(), 30_000)
    return () => clearInterval(interval)
  }, [])

  return {connectionStatus, health}
}
