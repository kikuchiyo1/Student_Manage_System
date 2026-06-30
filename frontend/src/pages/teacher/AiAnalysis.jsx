import React, { useEffect, useState } from 'react'
import { Card, Select, Row, Col, Statistic, Typography, Space, Empty, Spin, Tag } from 'antd'
import { BarChartOutlined } from '@ant-design/icons'
import { useSearchParams } from 'react-router-dom'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Text } = Typography

const SEGMENT_COLORS = { '0-59': '#ff4d4f', '60-69': '#faad14', '70-79': '#1677ff', '80-89': '#52c41a', '90-100': '#722ed1' }

export default function TeacherAiAnalysis() {
  const [searchParams] = useSearchParams()
  const [courses, setCourses] = useState([])
  const [courseId, setCourseId] = useState(searchParams.get('courseId') ? Number(searchParams.get('courseId')) : null)
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  useEffect(() => {
    request.get(`/courses/teacher/${bizId}`).then(res => setCourses(res.data || []))
  }, [])

  const load = async (id) => {
    setCourseId(id)
    setLoading(true)
    try {
      const res = await request.get(`/ai/teacher/analysis/${id}`)
      setData(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { if (courseId) load(courseId) }, [])

  const maxSeg = data ? Math.max(...Object.values(data.segments || {}), 1) : 1

  return (
    <div className="page-container">
      <Card title={<Space><BarChartOutlined /> AI 班级学情智能分析</Space>}>
        <Text type="secondary">智能分析班级成绩分布（优秀率、及格率、低分率），自动生成可视化学情报表</Text>
        <div style={{ marginTop: 16 }}>
          <Select style={{ width: 300 }} placeholder="请选择课程" value={courseId} onChange={load}
            options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）`, value: c.courseId }))} />
        </div>
      </Card>

      <Spin spinning={loading}>
        {data ? (
          <div style={{ marginTop: 16 }}>
            <Row gutter={16} className="mb-16">
              <Col span={4}><Card size="small"><Statistic title="总人数" value={data.totalStudents} /></Card></Col>
              <Col span={4}><Card size="small"><Statistic title="平均分" value={data.avgScore} valueStyle={{ color: '#1677ff' }} /></Card></Col>
              <Col span={4}><Card size="small"><Statistic title="优秀率" value={data.excellentRate} suffix="%" valueStyle={{ color: '#722ed1' }} /></Card></Col>
              <Col span={4}><Card size="small"><Statistic title="及格率" value={data.passRate} suffix="%" valueStyle={{ color: '#52c41a' }} /></Card></Col>
              <Col span={4}><Card size="small"><Statistic title="挂科率" value={data.failRate} suffix="%" valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
              <Col span={4}><Card size="small"><Statistic title="标准差" value={data.stdDev} valueStyle={{ color: '#faad14' }} /></Card></Col>
            </Row>

            <Card title="成绩分布" className="mb-16">
              {Object.entries(data.segments || {}).map(([seg, count]) => (
                <div key={seg} style={{ display: 'flex', alignItems: 'center', marginBottom: 12 }}>
                  <div style={{ width: 80 }}><Tag color={SEGMENT_COLORS[seg]}>{seg}</Tag></div>
                  <div style={{ flex: 1, background: '#f5f5f5', borderRadius: 4, height: 24, marginRight: 12 }}>
                    <div style={{
                      width: `${(count / maxSeg) * 100}%`, height: '100%',
                      background: SEGMENT_COLORS[seg], borderRadius: 4,
                      transition: 'width 0.5s', minWidth: count > 0 ? '20px' : 0
                    }} />
                  </div>
                  <div style={{ width: 50, textAlign: 'right', fontWeight: 600 }}>{count}人</div>
                </div>
              ))}
            </Card>

            <Card title="AI 教学建议">
              <div className="ai-report">{data.suggestion}</div>
            </Card>
          </div>
        ) : (
          !loading && <Card style={{ marginTop: 16 }}><Empty description="请选择课程进行 AI 学情分析" /></Card>
        )}
      </Spin>
    </div>
  )
}
