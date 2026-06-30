import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Table, Tag, Typography, Space, Button, Alert, Spin } from 'antd'
import { AlertOutlined, ReloadOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { Text } = Typography

const levelColor = { '高': 'red', '中': 'orange', '低': 'blue' }

export default function AdminAiAnomaly() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get('/ai/admin/anomaly')
      setData(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const columns = [
    { title: '类型', dataIndex: 'type', width: 110, render: v => <Tag color="volcano">{v}</Tag> },
    { title: '风险等级', dataIndex: 'level', width: 90, align: 'center', render: v => <Tag color={levelColor[v]}>{v}</Tag> },
    { title: '异常描述', dataIndex: 'desc' },
    { title: '整改建议', dataIndex: 'suggestion' }
  ]

  return (
    <div className="page-container">
      <Card title={<Space><AlertOutlined /> AI 异常数据筛查</Space>} extra={<Button icon={<ReloadOutlined />} onClick={loadData} loading={loading}>刷新</Button>}>
        <Text type="secondary">智能检测无效选课、虚假成绩、重复账号、异常退选记录，自动标记并推送整改提示</Text>
      </Card>
      <Spin spinning={loading}>
        {data && (
          <div style={{ marginTop: 16 }}>
            <Row gutter={16} className="mb-16">
              <Col span={6}><Card><Statistic title="异常总数" value={data.totalAnomalies} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="高危" value={data.highCount} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="中危" value={data.mediumCount} valueStyle={{ color: '#faad14' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="低危" value={data.lowCount} valueStyle={{ color: '#1677ff' }} /></Card></Col>
            </Row>
            <Alert type={data.totalAnomalies > 0 ? 'warning' : 'success'} message={data.summary} showIcon style={{ marginBottom: 16 }} />
            <Card title="异常数据明细">
              <Table dataSource={data.anomalies || []} columns={columns} rowKey={(r, i) => i} pagination={false} />
            </Card>
          </div>
        )}
      </Spin>
    </div>
  )
}
