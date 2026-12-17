import type {ReactElement} from 'react'
import {
  Alert,
  Button,
  Card,
  Col,
  Form,
  Input,
  InputNumber,
  Row,
  Spin,
  Statistic,
  Typography
} from 'antd'
import {Column, Gauge} from '@ant-design/charts'
import {useLoadTest} from './hooks/useLoadTest'
import type {StartTestRunRequest} from '../../shared/types/api'

export function LoadTestPage(): ReactElement {
  const {loading, error, result, submitTestRun} = useLoadTest()
  const [form] = Form.useForm<StartTestRunRequest>()

  function onFinish(values: StartTestRunRequest): void {
    void submitTestRun(values)
  }

  const successRate = result !== null && result.requestedSessions > 0
      ? result.successCount / result.requestedSessions
      : 0

  const distributionData = result !== null
      ? [
        {label: 'Erfolgreich', count: result.successCount},
        {label: 'Fehler', count: result.errorCount},
      ]
      : []

  return (
      <div className="max-w-4xl mx-auto">
        <Typography.Title level={3}>Load Test Runner</Typography.Title>

        <Card className="mb-6">
          <Form<StartTestRunRequest>
              form={form}
              layout="inline"
              onFinish={onFinish}
              initialValues={{tenantSlug: 'redline-central', sessionCount: 20, concurrency: 5}}
          >
            <Form.Item
                label="Tenant"
                name="tenantSlug"
                rules={[{required: true, message: 'Pflichtfeld'}]}
            >
              <Input placeholder="redline-central" style={{width: 180}}/>
            </Form.Item>

            <Form.Item
                label="Sessions"
                name="sessionCount"
                rules={[{required: true}]}
            >
              <InputNumber min={1} max={5000}/>
            </Form.Item>

            <Form.Item
                label="Concurrency"
                name="concurrency"
                rules={[{required: true}]}
            >
              <InputNumber min={1} max={500}/>
            </Form.Item>

            <Form.Item>
              <Button type="primary" htmlType="submit" loading={loading}>
                Test starten
              </Button>
            </Form.Item>
          </Form>
        </Card>

        {error !== null && (
            <Alert type="error" title={error} showIcon className="mb-6"/>
        )}

        {loading && (
            <div className="flex justify-center py-12">
              <Spin size="large"/>
            </div>
        )}

        {result !== null && !loading && (
            <>
              <Row gutter={16} className="mb-6">
                <Col span={6}>
                  <Card>
                    <Statistic
                        title="Erfolgreich"
                        value={result.successCount}
                        styles={{ value: { color: '#3f8600' } }}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card>
                    <Statistic
                        title="Fehler"
                        value={result.errorCount}
                        styles={{ value: { color: result.errorCount > 0 ? '#cf1322' : '#3f8600' } }}
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card>
                    <Statistic
                        title="Dauer"
                        value={result.durationMs ?? 0}
                        suffix="ms"
                    />
                  </Card>
                </Col>
                <Col span={6}>
                  <Card>
                    <Statistic
                        title="Throughput"
                        value={Number((result.throughputPerSecond ?? 0).toFixed(1))}
                        suffix="/s"
                        styles={{ value: { color: '#1677ff' } }}
                    />
                  </Card>
                </Col>
              </Row>

              <Row gutter={16}>
                <Col span={10}>
                  <Card title="Erfolgsrate">
                    <Gauge
                        percent={successRate}
                        height={220}
                        range={{color: ['#cf1322', '#faad14', '#3f8600']}}
                    />
                  </Card>
                </Col>
                <Col span={14}>
                  <Card title="Ergebnis-Verteilung">
                    <Column
                        data={distributionData}
                        xField="label"
                        yField="count"
                        height={220}
                        colorField="label"
                        scale={{color: {range: ['#3f8600', '#cf1322']}}}
                    />
                  </Card>
                </Col>
              </Row>
            </>
        )}
      </div>
  )
}