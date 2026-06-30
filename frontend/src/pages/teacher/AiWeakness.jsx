import React, { useEffect, useState } from 'react'
import { Card, Table, Tag, Drawer, Typography, Button, Space, Row, Col, Statistic } from 'antd'
import { AlertOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { Text } = Typography

const levelColor = { '高风险': 'red', '中风险': 'orange', '低风险': 'gold', '正常': 'green' }

export default function TeacherAiWeakness() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [detail, setDetail] = useState(null)
  const [drawerOpen, setDrawerOpen] = useState(false)

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get('/ai/teacher/weakness')
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const showDetail = async (studentId) => {
    try {
      const res = await request.get(`/ai/teacher/weakness/${studentId}`)
      setDetail(res.data)
      setDrawerOpen(true)
    } catch (e) {}
  }

  const columns = [
    { title: '学号', dataIndex: 'studentNo', width: 120 },
    { title: '姓名', dataIndex: 'studentName', width: 100 },
    { title: '平均分', dataIndex: 'avgScore', width: 90, align: 'center', render: v => <Text style={{ color: v < 60 ? '#ff4d4f' : '#333', fontWeight: 600 }}>{v}</Text> },
    { title: '挂科数', dataIndex: 'failCount', width: 80, align: 'center', render: v => v > 0 ? <Tag color="red">{v}门</Tag> : <Tag>0门</Tag> },
    { title: '成绩波动', dataIndex: 'stdDev', width: 90, align: 'center', render: v => v > 15 ? <Tag color="orange">波动大</Tag> : <Tag>稳定</Tag> },
    { title: '薄弱科目', dataIndex: 'weakestCourse', width: 120 },
    { title: '风险分', dataIndex: 'riskScore', width: 90, align: 'center', render: v => <Text style={{ color: v >= 70 ? '#ff4d4f' : v >= 40 ? '#faad14' : '#52c41a', fontWeight: 700 }}>{v}</Text> },
    { title: '等级', dataIndex: 'level', width: 90, align: 'center', render: v => <Tag color={levelColor[v]}>{v}</Tag> },
    { title: '操作', width: 90, align: 'center', render: (_, r) => <Button type="link" size="small" onClick={() => showDetail(r.studentId)}>详情</Button> }
  ]

  const highCount = data.filter(d => d.level === '高风险').length
  const midCount = data.filter(d => d.level === '中风险').length

  return (
    <div className="page-container">
      <Row gutter={16} className="mb-16">
        <Col span={8}><Card><Statistic title="重点关注学生" value={data.length} prefix={<AlertOutlined />} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
        <Col span={8}><Card><Statistic title="高风险" value={highCount} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
        <Col span={8}><Card><Statistic title="中风险" value={midCount} valueStyle={{ color: '#faad14' }} /></Card></Col>
      </Row>
      <Card title="AI 学生薄弱点识别 · 重点关注名单">
        <Table dataSource={data} columns={columns} rowKey="studentId" loading={loading} pagination={false} />
      </Card>

      <Drawer title="学生薄弱点详细分析" open={drawerOpen} onClose={() => setDrawerOpen(false)} width={560}>
        {detail && (
          <div>
            <Row gutter={16} className="mb-16">
              <Col span={6}><Statistic title="平均分" value={detail.avgScore} /></Col>
              <Col span={6}><Statistic title="挂科数" value={detail.failCount} suffix="门" valueStyle={{ color: '#ff4d4f' }} /></Col>
              <Col span={6}><Statistic title="标准差" value={detail.stdDev} /></Col>
              <Col span={6}><Statistic title="风险分" value={detail.riskScore} valueStyle={{ color: detail.riskScore >= 70 ? '#ff4d4f' : '#faad14' }} /></Col>
            </Row>
            <Card title="成绩明细" size="small" className="mb-16">
              <Table dataSource={detail.scores || []} rowKey="courseName" size="small" pagination={false}
                columns={[
                  { title: '课程', dataIndex: 'courseName' },
                  { title: '学分', dataIndex: 'credit', width: 70, align: 'center' },
                  { title: '难度', dataIndex: 'difficulty', width: 70, align: 'center' },
                  { title: '成绩', dataIndex: 'score', width: 80, align: 'center', render: v => <Text style={{ color: v < 60 ? '#ff4d4f' : '#52c41a', fontWeight: 600 }}>{v}</Text> }
                ]} />
            </Card>
            <Card title="AI 分析报告" size="small">
              <div className="ai-report">{detail.report}</div>
            </Card>
          </div>
        )}
      </Drawer>
    </div>
  )
}
