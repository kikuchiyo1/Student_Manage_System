import React, { useEffect, useState } from 'react'
import { Card, Table, Row, Col, Statistic, Tag, Typography } from 'antd'
import { BarChartOutlined, FireOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { Text } = Typography

export default function AdminStatistics() {
  const [overview, setOverview] = useState({})
  const [heat, setHeat] = useState([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    setLoading(true)
    Promise.all([
      request.get('/statistics/overview'),
      request.get('/statistics/course-selection')
    ]).then(([o, h]) => {
      setOverview(o.data || {})
      setHeat(h.data || [])
    }).finally(() => setLoading(false))
  }, [])

  const columns = [
    { title: '排名', width: 70, align: 'center', render: (_, __, idx) => <Tag color={idx < 3 ? 'red' : 'default'}>{idx + 1}</Tag> },
    { title: '课程名称', dataIndex: 'coursename' },
    { title: '任课教师', dataIndex: 'teachername', width: 100 },
    { title: '学分', dataIndex: 'credit', width: 70, align: 'center' },
    { title: '难度', dataIndex: 'difficulty', width: 70, align: 'center' },
    { title: '容量', dataIndex: 'capacity', width: 80, align: 'center' },
    { title: '已选人数', dataIndex: 'selectedcount', width: 90, align: 'center', render: v => <Text strong style={{ color: '#1677ff' }}>{v}</Text> },
    {
      title: '选课热度', width: 200,
      render: (_, r) => {
        const pct = r.capacity ? Math.min(100, (r.selectedcount / r.capacity) * 100) : 0
        return <div style={{ background: '#f5f5f5', borderRadius: 4, height: 16 }}><div style={{ width: `${pct}%`, height: '100%', background: pct > 80 ? '#ff4d4f' : pct > 50 ? '#faad14' : '#52c41a', borderRadius: 4 }} /></div>
      }
    }
  ]

  return (
    <div className="page-container">
      <Row gutter={16} className="mb-16">
        <Col span={6}><Card><Statistic title="学生总数" value={overview.studentCount} /></Card></Col>
        <Col span={6}><Card><Statistic title="教师总数" value={overview.teacherCount} /></Card></Col>
        <Col span={6}><Card><Statistic title="课程总数" value={overview.courseCount} /></Card></Col>
        <Col span={6}><Card><Statistic title="选课记录" value={overview.selectionCount} valueStyle={{ color: '#722ed1' }} /></Card></Col>
      </Row>
      <Card title={<><FireOutlined /> 选课热度排行</>}>
        <Table dataSource={heat} columns={columns} rowKey="coursename" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
