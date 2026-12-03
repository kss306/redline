import type {ReactElement} from "react"
import {useState} from "react"
import {Button, Checkbox, Input, Typography} from "antd"
import type {LayaQuestion} from "../../../shared/types/laya"
import {DEFAULT_STATE, DEMO_QUESTIONS} from "../constants"

interface DecisionFormProps {
  onSubmit: (state: string, questions: Record<string, LayaQuestion>) => void
  isLoading: boolean
}

const CHECKBOX_OPTIONS = Object.entries(DEMO_QUESTIONS).map(([key, {label, question}]) => ({
  label: (
      <span>
      {label}{" "}
        <Typography.Text type="secondary" className="font-mono text-xs">
        {question.type}
      </Typography.Text>
    </span>
  ),
  value: key,
}))

export function DecisionForm({onSubmit, isLoading}: DecisionFormProps): ReactElement {
  const [stateText, setStateText] = useState<string>(DEFAULT_STATE)
  const [selectedKeys, setSelectedKeys] = useState<string[]>(Object.keys(DEMO_QUESTIONS))

  const handleSubmit = (): void => {
    const activeQuestions: Record<string, LayaQuestion> = {}
    for (const key of selectedKeys) {
      const def = DEMO_QUESTIONS[key]
      if (def !== undefined) {
        activeQuestions[key] = def.question
      }
    }
    onSubmit(stateText, activeQuestions)
  }

  const handleCheckboxChange = (values: (string | number | boolean)[]): void => {
    setSelectedKeys(values.filter((v): v is string => typeof v === "string"))
  }

  return (
      <div>
        <div className="mb-4">
          <Typography.Text strong className="block mb-2">Sachverhalt</Typography.Text>
          <Input.TextArea
              rows={4}
              value={stateText}
              onChange={(e) => setStateText(e.target.value)}
              placeholder="Beschreibe den Sachverhalt …"
          />
        </div>
        <div className="mb-6">
          <Typography.Text strong className="block mb-2">Fragen</Typography.Text>
          <Checkbox.Group
              options={CHECKBOX_OPTIONS}
              value={selectedKeys}
              onChange={handleCheckboxChange}
          />
        </div>
        <Button
            type="primary"
            onClick={handleSubmit}
            loading={isLoading}
            disabled={stateText.trim() === "" || selectedKeys.length === 0}
        >
          Entscheidung anfragen
        </Button>
      </div>
  )
}