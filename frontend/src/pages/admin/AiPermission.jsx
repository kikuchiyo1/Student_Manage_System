import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Table, Tag, Typography, Space, Button, Alert, Spin } from 'antd'
import { SafetyOutlined, ReloadOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { Text } = Typography

const levelColor = { '高': 'red', '中': 'orange', '低': 'blue' }

export default function AdminAiPermission() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get('/ai/admin/permission')
      setData(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const columns = [
    { title: '类型', dataIndex: 'type', width: 110, render: v => <Tag color="magenta">{v}</Tag> },
    { title: '风险等级', dataIndex: 'level', width: 90, align: 'center', render: v => <Tag color={levelColor[v]}>{v}</Tag> },
    { title: '用户', dataIndex: 'user', width: 100 },
    { title: '角色', dataIndex: 'role', width: 80, align: 'center' },
    { title: '描述', dataIndex: 'desc' },
    { title: '处置建议', dataIndex: 'suggestion' }
  ]

  return (
    <div className="page-container">
      <Card title={<Space><SafetyOutlined /> AI 智能权限校验</Space>} extra={<Button icon={<ReloadOutlined />} onClick={loadData} loading={loading}>刷新</Button>}>
        <Text type="secondary">基于用户操作行为，智能识别越权操作、异常登录、批量数据篡改风险</Text>
      </Card>
      <Spin spinning={loading}>
        {data && (
          <div style={{ marginTop: 16 }}>
            <Row gutter={16} className="mb-16">
              <Col span={8}><Card><Statistic title="风险事件总数" value={data.totalRisks} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
              <Col span={8}><Card><Statistic title="高危事件" value={data.highCount} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
              <Col span={8}><Card><Statistic title="中危事件" value={data.mediumCount} valueStyle={{ color: '#faad14' }} /></Card></Col>
            </Row>
            <Alert type={data.totalRisks > 0 ? 'warning' : 'success'} message={data.summary} showIcon style={{ marginBottom: 16 }} />
            <Card title="风险事件明细">
              <Table dataSource={data.risks || []} columns={columns} rowKey={(r, i) => i} pagination={false} />
            </Card>
          </div>
        )}
      </Spin>
    </div>
  )
}
