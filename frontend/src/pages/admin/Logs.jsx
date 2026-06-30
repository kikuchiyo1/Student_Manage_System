import React, { useEffect, useState } from 'react'
import { Card, Table, Tag, Typography, Space, Button } from 'antd'
import request from '../../utils/request'

const { Text } = Typography

export default function AdminLogs() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [page, setPage] = useState({ current: 1, size: 10 })
  const [total, setTotal] = useState(0)

  const loadData = async (p = page) => {
    setLoading(true)
    try {
      const res = await request.get('/logs/page', { params: { current: p.current, size: p.size } })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const riskColor = { NORMAL: 'green', LOW: 'blue', MEDIUM: 'orange', HIGH: 'red' }
  const roleText = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }

  const columns = [
    { title: '时间', dataIndex: 'createTime', width: 170 },
    { title: '用户名', dataIndex: 'username', width: 110 },
    { title: '角色', dataIndex: 'role', width: 80, align: 'center', render: v => roleText[v] || v },
    { title: '操作', dataIndex: 'operation' },
    { title: 'IP地址', dataIndex: 'ip', width: 130 },
    { title: '风险等级', dataIndex: 'riskLevel', width: 100, align: 'center', render: v => <Tag color={riskColor[v]}>{v}</Tag> }
  ]

  return (
    <div className="page-container">
      <Card title="操作日志" extra={<Button onClick={() => loadData()}>刷新</Button>}>
        <Table dataSource={data} columns={columns} rowKey="logId" loading={loading}
          pagination={{ current: page.current, pageSize: page.size, total, showTotal: t => `共 ${t} 条`,
            onChange: (current, size) => { setPage({ current, size }); loadData({ current, size }) } }}
        />
      </Card>
    </div>
  )
}
