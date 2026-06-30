import React, { useEffect, useState } from 'react'
import { Card, Select, Alert, Row, Col, Statistic, Typography, Space, Empty, Spin, Tag } from 'antd'
import { SafetyOutlined } from '@ant-design/icons'
import { useSearchParams } from 'react-router-dom'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Text } = Typography

export default function TeacherAiScoreCheck() {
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
      const res = await request.get(`/ai/teacher/score-check/${id}`)
      setData(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { if (courseId) load(courseId) }, [])

  return (
    <div className="page-container">
      <Card title={<Space><SafetyOutlined /> AI 成绩合理性校验</Space>}>
        <Text type="secondary">录入成绩后，AI 自动校验分数过高/过低、批量同分、成绩断层等异常</Text>
        <div style={{ marginTop: 16 }}>
          <Select style={{ width: 300 }} placeholder="请选择课程" value={courseId} onChange={load}
            options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）`, value: c.courseId }))} />
        </div>
      </Card>

      <Spin spinning={loading}>
        {data ? (
          <div style={{ marginTop: 16 }}>
            <Row gutter={16} className="mb-16">
              <Col span={8}><Card><Statistic title="已录入成绩" value={data.totalScored} suffix="条" /></Card></Col>
              <Col span={8}><Card><Statistic title="平均分" value={data.avgScore} valueStyle={{ color: '#1677ff' }} /></Card></Col>
              <Col span={8}><Card><Statistic title="标准差" value={data.stdDev} valueStyle={{ color: '#faad14' }} /></Card></Col>
            </Row>
            <Card title={<Space>校验结果 {data.hasAnomaly ? <Tag color="red">发现异常</Tag> : <Tag color="green">正常</Tag>}</Space>}>
              {data.hasAnomaly ? (
                data.anomalies.map((a, i) => (
                  <Alert key={i} type="warning" message={a} showIcon style={{ marginBottom: 8 }} />
                ))
              ) : (
                <Alert type="success" message="成绩录入规范，未发现异常。" showIcon />
              )}
              {data.summary && <div style={{ marginTop: 12 }}><Text type="secondary">{data.summary}</Text></div>}
            </Card>
          </div>
        ) : (
          !loading && <Card style={{ marginTop: 16 }}><Empty description="请选择课程进行成绩校验" /></Card>
        )}
      </Spin>
    </div>
  )
}
