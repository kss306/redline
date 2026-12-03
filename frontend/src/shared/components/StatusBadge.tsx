import type {ReactElement} from "react"
import {Badge} from "antd"
import type {BadgeProps} from "antd"
import {useAiStatus} from "../hooks/useAiStatus"
import type {AiConnectionStatus} from "../hooks/useAiStatus"

type AntBadgeStatus = NonNullable<BadgeProps["status"]>

const BADGE_STATUS: Record<AiConnectionStatus, AntBadgeStatus> = {
  loading: "processing",
  ok: "success",
  degraded: "warning",
  error: "error",
}

export function StatusBadge(): ReactElement {
  const {connectionStatus, health} = useAiStatus()

  const text =
      connectionStatus === "ok"
          ? `AI online · v${health?.version ?? "?"}`
          : {
            loading: "AI prüft …",
            degraded: "Modell lädt …",
            error: "AI nicht erreichbar",
          }[connectionStatus]

  return (
      <div className="flex items-center gap-2">
        <Badge status={BADGE_STATUS[connectionStatus]} />
        <span className="text-white text-sm">{text}</span>
      </div>
  )

}
