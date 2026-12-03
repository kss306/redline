import type {ReactElement} from "react"
import {Layout, Typography} from "antd"
import {Routes, Route} from "react-router"
import {StatusBadge} from "./shared/components/StatusBadge"
import {TestbenchPage} from "./features/testbench/TestbenchPage"

export default function App(): ReactElement {
  return (
      <Layout style={{minHeight: "100vh"}}>
        <Layout.Header className="flex items-center justify-between px-6">
          <Typography.Text strong style={{color: "white", fontSize: 16}}>
            redline
          </Typography.Text>
          <StatusBadge/>
        </Layout.Header>
        <Layout.Content className="p-6">
          <Routes>
            <Route path="/" element={<TestbenchPage/>}/>
          </Routes>
        </Layout.Content>
      </Layout>
  )
}