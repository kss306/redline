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
  choice?: string
  score?: number
  noul?: number
  probabilities?: Record<string, number>
  prediction_set?: string[]
  abstain: boolean
  route: "auto" | "review"
  answer_confidence?: number
  unbound?: boolean
}
