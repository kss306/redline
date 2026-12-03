export interface LayaChoice {
  type: "choice"
  instructions: string
  criteria: Record<string, string>
}

export interface LayaScore {
  type: "score"
  instructions: string
  criteria: string[]
}

export interface LayaNoul {
  type: "noul"
  instructions: string
}

export type LayaQuestion = LayaChoice | LayaScore | LayaNoul

export interface LayaAnswerResult {
  choice?: string | null
  score?: number | null
  noul?: number | null
  probabilities?: Record<string, number> | null
  prediction_set?: string[] | null
  abstain: boolean
  route: "auto" | "review"
  answer_confidence?: number | null
  unbound?: boolean | null
}
