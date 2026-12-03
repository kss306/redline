import type {ReactElement} from "react"
import {Alert, Card, Progress, Statistic, Tag, Typography} from "antd"
import type {LayaAnswerResult, LayaQuestion} from "../../../shared/types/laya"

interface AnswerCardProps {
  questionKey: string
  label: string
  question: LayaQuestion | undefined
  answer: LayaAnswerResult
}

function renderAnswer(answer: LayaAnswerResult, question: LayaQuestion | undefined): ReactElement {
  if (answer.abstain) {
    return <Alert title="Abstain - keine sichere Antwort" type="warning" showIcon/>
  }

  if (answer.choice != null) {
    return (
        <div>
          <Typography.Text strong className="text-base">{answer.choice}</Typography.Text>
          {answer.probabilities != null && (
              <div className="mt-2">
                {Object.entries(answer.probabilities)
                .sort(([, a], [, b]) => b - a)
                .map(([option, prob]) => (
                    <div key={option} className="flex items-center gap-2 mb-1">
                      <Typography.Text type="secondary" className="w-20 truncate shrink-0 text-xs">
                        {option}
                      </Typography.Text>
                      <div className="flex-1">
                        <Progress percent={Math.round(prob * 100)} size="small"/>
                      </div>
                    </div>
                ))}
              </div>
          )}
        </div>
    )
  }

  if (answer.score != null) {
    const scoreLabels = question?.type === "score" ? question.criteria : []
    const scoreIndex = Math.round(answer.score)
    const scoreLabel = scoreLabels[scoreIndex] ?? `Stufe ${scoreIndex + 1}`
    return (
        <div>
          <Typography.Text strong className="text-lg">{scoreLabel}</Typography.Text>
          <br/>
          <Typography.Text type="secondary" className="text-xs">
            Stufe {scoreIndex + 1} / {scoreLabels.length}
          </Typography.Text>
        </div>
    )
  }

  if (answer.noul != null) {
    return (
        <div>
          <Statistic value={(answer.noul * 100).toFixed(1)} suffix="%"/>
          <Typography.Text type="secondary"
                           className="text-xs">Ja-Wahrscheinlichkeit</Typography.Text>
        </div>
    )
  }

  return <Typography.Text type="secondary">Keine Antwort</Typography.Text>
}

export function AnswerCard({questionKey, label, question, answer}: AnswerCardProps): ReactElement {
  return (
      <Card
          size="small"
          title={
            <div>
              <Typography.Text strong>{label}</Typography.Text>
              <br/>
              <Typography.Text type="secondary"
                               className="font-mono text-xs">{questionKey}</Typography.Text>
            </div>
          }
          extra={<Tag color={answer.route === "auto" ? "success" : "warning"}>{answer.route}</Tag>}
      >
        {renderAnswer(answer, question)}
        {answer.prediction_set != null && answer.prediction_set.length > 1 && (
            <Typography.Text type="secondary" className="text-xs mt-2 block">
              Ambig: {answer.prediction_set.join(", ")}
            </Typography.Text>
        )}
      </Card>
  )
}
