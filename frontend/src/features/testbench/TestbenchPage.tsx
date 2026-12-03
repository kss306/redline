import type {ReactElement} from "react"
import {Alert, Col, Divider, Row, Typography} from "antd"
import type {LayaQuestion} from "../../shared/types/laya"
import {useDecide} from "./hooks/useDecide"
import {AnswerCard} from "./components/AnswerCard"
import {DecisionForm} from "./components/DecisionForm"
import {DEMO_QUESTIONS} from "./constants"

export function TestbenchPage(): ReactElement {
  const {result, isLoading, error, submit} = useDecide()

  const handleFormSubmit = (state: string, questions: Record<string, LayaQuestion>): void => {
    void submit({state, questions})
  }

  return (
      <div className="max-w-4xl mx-auto">
        <Typography.Title level={4}>Laya Testbench</Typography.Title>
        <DecisionForm onSubmit={handleFormSubmit} isLoading={isLoading}/>
        {error !== null && <Alert title={error} type="error" showIcon className="mt-4"/>}
        {result !== null && (
            <>
              <Divider/>
              <div className="flex items-center justify-between mb-4">
                <Typography.Title level={5} className="mb-0">Ergebnisse</Typography.Title>
                <Typography.Text type="secondary" className="font-mono text-xs">
                  {result.modelUsed}
                </Typography.Text>
              </div>
              <Row gutter={[16, 16]}>
                {Object.entries(result.answers).map(([key, answer]) => (
                    <Col key={key} xs={24} sm={12} lg={8}>
                      <AnswerCard
                          questionKey={key}
                          label={DEMO_QUESTIONS[key]?.label ?? key}
                          question={DEMO_QUESTIONS[key]?.question}
                          answer={answer}
                      />
                    </Col>
                ))}
              </Row>
            </>
        )}
      </div>
  )
}