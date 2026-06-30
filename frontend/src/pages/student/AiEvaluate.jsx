import React, { useEffect, useState } from 'react'
import { Card, Select, Row, Col, Tag, Typography, Space, Empty, Spin, Statistic } from 'antd'
import { StarOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { Title, Text } = Typography

export default function AiEvaluate() {
  const [courses, setCourses] = useState([])
  const [courseId, setCourseId] = useState(null)
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    request.get('/courses/page', { params: { size: 100 } }).then(res => {
      setCourses(res.data.records || [])
    })
  }, [])

  const loadEval = async (id) => {
    setCourseId(id)
    setLoading(true)
    try {
      const res = await request.get(`/ai/student/evaluate/${id}`)
      setData(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  return (
    <div className="page-container">
      <Card title={<Space><StarOutlined /> AI 课程测评分析</Space>}>
        <Text type="secondary">整合课程历年评分、挂科率、难度系数，生成 AI 测评报告</Text>
        <Select
          style={{ width: '100%', marginTop: 16 }}
          placeholder="请选择课程查看测评"
          value={courseId}
          onChange={loadEval}
          options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）`, value: c.courseId }))}
        />
      </Card>

      <Spin spinning={loading}>
        {data ? (
          <div style={{ marginTop: 16 }}>
            <Row gutter={16} className="mb-16">
              <Col span={6}><Card><Statistic title="难度指数" value={data.difficultyIndex} suffix="/5" valueStyle={{ color: '#fa541c' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="性价比" value={data.costPerformance} suffix="/5" valueStyle={{ color: '#52c41a' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="推荐指数" value={data.recommendIndex} suffix="/5" valueStyle={{ color: '#722ed1' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="推荐星级" value={data.recommendStars} /></Card></Col>
            </Row>
            <Row gutter={16} className="mb-16">
              <Col span={6}><Card><Statistic title="历史选课" value={data.totalStudents} suffix="人" /></Card></Col>
              <Col span={6}><Card><Statistic title="平均分" value={data.avgScore} valueStyle={{ color: '#1677ff' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="及格率" value={data.passRate} suffix="%" valueStyle={{ color: '#52c41a' }} /></Card></Col>
              <Col span={6}><Card><Statistic title="挂科率" value={data.failRate} suffix="%" valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
            </Row>
            <Card title="AI 测评报告">
              <div className="ai-report">{data.report}</div>
            </Card>
          </div>
        ) : (
          !loading && <Card style={{ marginTop: 16 }}><Empty description="请选择课程查看测评报告" /></Card>
        )}
      </Spin>
    </div>
  )
}
