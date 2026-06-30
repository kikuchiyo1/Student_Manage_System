import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Table, Tag, Typography, Spin, Button, Space } from 'antd'
import { RobotOutlined, ReloadOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { Text } = Typography

export default function AdminAiStatistics() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get('/ai/admin/report')
      setData(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const heatColumns = [
    { title: '课程', dataIndex: 'coursename' },
    { title: '教师', dataIndex: 'teachername', width: 90 },
    { title: '容量', dataIndex: 'capacity', width: 70, align: 'center' },
    { title: '已选', dataIndex: 'selectedcount', width: 70, align: 'center', render: v => <Text strong style={{ color: '#1677ff' }}>{v}</Text> }
  ]
  const satColumns = [
    { title: '课程', dataIndex: 'courseName' },
    { title: '平均分', dataIndex: 'avgScore', width: 90, align: 'center', render: v => <Text style={{ color: v >= 80 ? '#52c41a' : '#333', fontWeight: 600 }}>{v}</Text> },
    { title: '及格率', dataIndex: 'passRate', width: 90, align: 'center', render: v => v + '%' },
    { title: '满意度(5分制)', dataIndex: 'satisfaction', width: 120, align: 'center', render: v => <Tag color="purple">{v}</Tag> }
  ]

  return (
    <div className="page-container">
      <Card title={<Space><RobotOutlined /> AI 选课数据智能统计</Space>} extra={<Button icon={<ReloadOutlined />} onClick={loadData} loading={loading}>刷新</Button>}>
        <Text type="secondary">自动统计全校选课热度、课程满意度、学分完成情况，生成数据分析报告</Text>
      </Card>
      <Spin spinning={loading}>
        {data && (
          <div style={{ marginTop: 16 }}>
            <Row gutter={16} className="mb-16">
              <Col span={6}><Card><Statistic title="课程总数" value={data.totalCourses} /></Card></Col>
              <Col span={6}><Card><Statistic title="学生总数" value={data.totalStudents} /></Card></Col>
              <Col span={6}><Card><Statistic title="整体平均分" value={data.overallAvgScore} valueStyle={{ color: '#1677ff' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="人均已修学分" value={data.avgCredits} suffix="分" valueStyle={{ color: '#faad14' }} /></Card></Col>
            </Row>
            <Row gutter={16} className="mb-16">
              <Col span={12}>
                <Card title="选课热度排行">
                  <Table dataSource={data.heatRanking || []} columns={heatColumns} rowKey="coursename" size="small" pagination={false} />
                </Card>
              </Col>
              <Col span={12}>
                <Card title="课程满意度排行">
                  <Table dataSource={data.satisfactionRanking || []} columns={satColumns} rowKey="courseName" size="small" pagination={false} />
                </Card>
              </Col>
            </Row>
            <Card title="AI 数据分析报告">
              <div className="ai-report">{data.report}</div>
            </Card>
          </div>
        )}
      </Spin>
    </div>
  )
}
