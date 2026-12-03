import type {LayaAnswerResult, LayaQuestion} from "./laya";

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