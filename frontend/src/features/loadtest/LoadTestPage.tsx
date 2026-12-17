import type { ReactElement } from 'react'
import {
  Alert, Badge, Button, Card, Col, Descriptions,
  Form, Input, InputNumber, Progress, Row, Spin,
  Statistic, Table, Tag, Typography
} from 'antd'
import type { ColumnsType } from 'antd/es/table'
import { Area, Column, Line, Scatter } from '@ant-design/charts'
import { useLoadTest } from './hooks/useLoadTest'
import { useTestRunHistory } from './hooks/useTestRunHistory'
import type { SessionSampleResponse, StartTestRunRequest, TestRunResponse } from '../../shared/types/api'

// --- Daten-Transformationen ---

const LATENCY_BUCKETS = [
  { label: '0–5ms', min: 0, max: 5 },
  { label: '5–10ms', min: 5, max: 10 },
  { label: '10–20ms', min: 10, max: 20 },
  { label: '20–50ms', min: 20, max: 50 },
  { label: '50–100ms', min: 50, max: 100 },
  { label: '100+ms', min: 100, max: Infinity },
]

function buildHistogram(samples: SessionSampleResponse[]): { bucket: string; count: number }[] {
  return LATENCY_BUCKETS.map(b => ({
    bucket: b.label,
    count: samples.filter(s => s.durationMs >= b.min && s.durationMs < b.max).length,
  }))
}

function buildScatterData(samples: SessionSampleResponse[]): { startMs: number; durationMs: number; ergebnis: string }[] {
  return samples.map(s => ({
    startMs: s.startMs,
    durationMs: s.durationMs,
    ergebnis: s.success ? 'Erfolgreich' : 'Fehler',
  }))
}

function buildThroughputData(samples: SessionSampleResponse[]): { zeitfenster: string; abgeschlossen: number }[] {
  if (samples.length === 0) return []
  const bucketMs = 100
  const maxTime = Math.max(...samples.map(s => s.startMs + s.durationMs))
  const count = Math.ceil(maxTime / bucketMs)
  return Array.from({ length: count }, (_, i) => {
    const start = i * bucketMs
    const end = start + bucketMs
    return {
      zeitfenster: `${start}ms`,
      abgeschlossen: samples.filter(s => {
        const done = s.startMs + s.durationMs
        return done >= start && done < end
      }).length,
    }
  })
}

function buildCdfData(samples: SessionSampleResponse[]): { percentile: number; latenzMs: number }[] {
  const sorted = [...samples].sort((a, b) => a.durationMs - b.durationMs)
  return sorted.map((s, i) => ({
    percentile: Math.round(((i + 1) / sorted.length) * 100),
    latenzMs: s.durationMs,
  }))
}

// --- Hilfsfunktionen ---

function formatDate(iso: string): string {
  return new Date(iso).toLocaleString('de-DE', {
    day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit',
  })
}

function statusTag(status: string): ReactElement {
  const color = status === 'COMPLETED' ? 'success' : status === 'FAILED' ? 'error' : 'processing'
  return <Tag color={color}>{status}</Tag>
}

// --- History Tabelle ---

const HISTORY_COLUMNS: ColumnsType<TestRunResponse> = [
  { title: 'ID', dataIndex: 'testRunId', width: 60 },
  { title: 'Tenant', dataIndex: 'tenantSlug', ellipsis: true },
  { title: 'Sessions', dataIndex: 'requestedSessions', width: 80 },
  { title: 'Status', dataIndex: 'status', width: 110, render: statusTag },
  { title: 'Erfolg', dataIndex: 'successCount', width: 70, render: (v: number) => <span style={{ color: '#3f8600' }}>{v}</span> },
  { title: 'Fehler', dataIndex: 'errorCount', width: 65, render: (v: number) => <span style={{ color: v > 0 ? '#cf1322' : undefined }}>{v}</span> },
  { title: 'P95 (ms)', dataIndex: 'p95Ms', width: 80 },
  { title: 'Throughput', dataIndex: 'throughputPerSecond', width: 100, render: (v: number | null) => v != null ? `${v.toFixed(1)}/s` : '—' },
  { title: 'Gestartet', dataIndex: 'startedAt', render: formatDate },
]

// --- Detail-Ansicht ---

interface RunDetailProps {
  run: TestRunResponse
  loading: boolean
}

function RunDetail({ run, loading }: RunDetailProps): ReactElement {
  if (loading) {
    return <div className="flex justify-center py-16"><Spin size="large" /></div>
  }

  const samples = run.sessionSamples ?? []
  const successRate = run.requestedSessions > 0 ? run.successCount / run.requestedSessions : 0

  return (
    <div>
      <Typography.Title level={4} className="mb-4">
        Run #{run.testRunId} — {run.tenantSlug} &nbsp; {statusTag(run.status)}
      </Typography.Title>

      {/* Konfigurations-Übersicht */}
      <Card className="mb-4" size="small">
        <Descriptions column={4} size="small">
          <Descriptions.Item label="Sessions">{run.requestedSessions}</Descriptions.Item>
          <Descriptions.Item label="Concurrency">{run.concurrency}</Descriptions.Item>
          <Descriptions.Item label="Gestartet">{formatDate(run.startedAt)}</Descriptions.Item>
          <Descriptions.Item label="Dauer">{run.durationMs != null ? `${run.durationMs}ms` : '—'}</Descriptions.Item>
        </Descriptions>
      </Card>

      {/* Erfolgsrate */}
      <Card className="mb-4" size="small">
        <Row gutter={16} align="middle">
          <Col span={4}>
            <Statistic title="Erfolgreich" value={run.successCount} styles={{ value: { color: '#3f8600' } }} />
          </Col>
          <Col span={4}>
            <Statistic title="Fehler" value={run.errorCount} styles={{ value: { color: run.errorCount > 0 ? '#cf1322' : '#3f8600' } }} />
          </Col>
          <Col span={16}>
            <Typography.Text type="secondary" className="text-xs">Erfolgsrate</Typography.Text>
            <Progress
              percent={Math.round(successRate * 100)}
              status={successRate === 1 ? 'success' : successRate < 0.9 ? 'exception' : 'normal'}
              strokeColor={successRate === 1 ? '#3f8600' : undefined}
            />
          </Col>
        </Row>
      </Card>

      {/* Latenz-Statistiken */}
      <Row gutter={12} className="mb-4">
        {[
          { label: 'Min', value: run.minMs, unit: 'ms' },
          { label: 'Avg', value: run.avgMs != null ? run.avgMs.toFixed(1) : null, unit: 'ms' },
          { label: 'P50', value: run.p50Ms, unit: 'ms' },
          { label: 'P95', value: run.p95Ms, unit: 'ms' },
          { label: 'P99', value: run.p99Ms, unit: 'ms' },
          { label: 'P99.9', value: run.p999Ms, unit: 'ms' },
          { label: 'Max', value: run.maxMs, unit: 'ms' },
          { label: 'StdDev', value: run.stdDevMs != null ? run.stdDevMs.toFixed(2) : null, unit: 'ms' },
          { label: 'Throughput', value: run.throughputPerSecond != null ? run.throughputPerSecond.toFixed(1) : null, unit: '/s' },
        ].map(s => (
          <Col key={s.label} span={Math.floor(24 / 9)}>
            <Card size="small">
              <Statistic
                title={s.label}
                value={s.value ?? '—'}
                suffix={s.value != null ? s.unit : ''}
                styles={{ value: { fontSize: 16 } }}
              />
            </Card>
          </Col>
        ))}
      </Row>

      {/* Charts */}
      {samples.length > 0 && (
        <Row gutter={16}>
          <Col span={12}>
            <Card title="Latenz-Histogramm" className="mb-4">
              <Column
                data={buildHistogram(samples)}
                xField="bucket"
                yField="count"
                height={200}
                label={{ position: 'top' }}
              />
            </Card>
          </Col>
          <Col span={12}>
            <Card title="CDF — Kumulative Verteilung" className="mb-4">
              <Line
                data={buildCdfData(samples)}
                xField="percentile"
                yField="latenzMs"
                height={200}
              />
            </Card>
          </Col>
          <Col span={12}>
            <Card title="Session-Timeline (Start vs. Latenz)">
              <Scatter
                data={buildScatterData(samples)}
                xField="startMs"
                yField="durationMs"
                colorField="ergebnis"
                height={220}
                scale={{ color: { range: ['#3f8600', '#cf1322'] } }}
              />
            </Card>
          </Col>
          <Col span={12}>
            <Card title="Throughput-Verlauf (Sessions/100ms)">
              <Area
                data={buildThroughputData(samples)}
                xField="zeitfenster"
                yField="abgeschlossen"
                height={220}
              />
            </Card>
          </Col>
        </Row>
      )}

      {samples.length === 0 && (
        <Alert title="Keine Session-Daten verfügbar für diesen Run." type="info" showIcon />
      )}
    </div>
  )
}

// --- Haupt-Komponente ---

export function LoadTestPage(): ReactElement {
  const { loading, error, submitTestRun } = useLoadTest()
  const { runs, selectedRun, loadingHistory, loadingDetail, selectRun, setSelectedRun, refresh } =
    useTestRunHistory()
  const [form] = Form.useForm<StartTestRunRequest>()

  async function onFinish(values: StartTestRunRequest): Promise<void> {
    const result = await (async () => {
      try {
        return await submitTestRun(values)
      } catch {
        return null
      }
    })()
    if (result !== null) {
      setSelectedRun(result)
      void refresh()
    }
  }

  return (
    <div>
      <Typography.Title level={3}>Load Test Runner</Typography.Title>

      {/* Form */}
      <Card className="mb-6">
        <Form<StartTestRunRequest>
          form={form}
          layout="inline"
          onFinish={values => { void onFinish(values) }}
          initialValues={{ tenantSlug: 'redline-central', sessionCount: 20, concurrency: 5 }}
        >
          <Form.Item label="Tenant" name="tenantSlug" rules={[{ required: true, message: 'Pflichtfeld' }]}>
            <Input placeholder="redline-central" style={{ width: 200 }} />
          </Form.Item>
          <Form.Item label="Sessions" name="sessionCount" rules={[{ required: true }]}>
            <InputNumber min={1} max={5000} />
          </Form.Item>
          <Form.Item label="Concurrency" name="concurrency" rules={[{ required: true }]}>
            <InputNumber min={1} max={500} />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>
              Test starten
            </Button>
          </Form.Item>
        </Form>
        {error !== null && <Alert type="error" title={error} showIcon className="mt-3" />}
      </Card>

      <Row gutter={24}>
        {/* History */}
        <Col span={selectedRun !== null ? 10 : 24}>
          <Card
            title={
              <span>
                Letzte Runs &nbsp;
                <Badge count={runs.length} color="blue" />
              </span>
            }
            extra={<Button size="small" onClick={() => { void refresh() }} loading={loadingHistory}>Aktualisieren</Button>}
          >
            <Table<TestRunResponse>
              columns={HISTORY_COLUMNS}
              dataSource={runs}
              rowKey="testRunId"
              size="small"
              pagination={false}
              loading={loadingHistory}
              scroll={{ x: true }}
              rowClassName={row => row.testRunId === selectedRun?.testRunId ? 'ant-table-row-selected' : ''}
              onRow={row => ({
                onClick: () => { void selectRun(row.testRunId) },
                style: { cursor: 'pointer' },
              })}
            />
          </Card>
        </Col>

        {/* Detail */}
        {selectedRun !== null && (
          <Col span={14}>
            <Card>
              <RunDetail run={selectedRun} loading={loadingDetail} />
            </Card>
          </Col>
        )}
      </Row>
    </div>
  )
}
