import type {ReactElement} from 'react'
import {Layout, Menu, Typography} from 'antd'
import {Route, Routes, useLocation, useNavigate} from 'react-router'
import {StatusBadge} from './shared/components/StatusBadge'
import {TestbenchPage} from './features/testbench/TestbenchPage'
import {LoadTestPage} from './features/loadtest/LoadTestPage'

const NAV_ITEMS = [
  {key: '/', label: 'Testbench'},
  {key: '/loadtest', label: 'Load Test'},
]

export default function App(): ReactElement {
  const navigate = useNavigate()
  const location = useLocation()

  return (
      <Layout className="min-h-screen">
        <Layout.Header className="flex items-center gap-8 px-6">
          <Typography.Text strong className="text-white text-base shrink-0">
            redline
          </Typography.Text>

          <Menu
              mode="horizontal"
              theme="dark"
              selectedKeys={[location.pathname]}
              items={NAV_ITEMS}
              onClick={({key}) => {
                navigate(key)
              }}
              className="flex-1 min-w-0"
          />

          <div className="shrink-0">
            <StatusBadge/>
          </div>
        </Layout.Header>

        <Layout.Content className="p-6">
          <Routes>
            <Route path="/" element={<TestbenchPage/>}/>
            <Route path="/loadtest" element={<LoadTestPage/>}/>
          </Routes>
        </Layout.Content>
      </Layout>
  )
}