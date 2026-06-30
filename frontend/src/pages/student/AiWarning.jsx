import React, { useEffect, useState } from 'react'
import { Card, Select, Button, Tag, Typography, Space, Alert, Empty, Row, Col, Statistic } from 'antd'
import { SafetyCertificateOutlined, WarningOutlined } from '@ant-design/icons'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Title, Text } = Typography

const levelMap = {
  HIGH: { color: 'red', text: '高风险' },
  MEDIUM: { color: 'orange', text: '中风险' },
  LOW: { color: 'gold', text: '低风险' },
  NONE: { color: 'green', text: '无风险' }
}

export default function AiWarning() {
  const [courses, setCourses] = useState([])
  const [courseId, setCourseId] = useState(null)
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  useEffect(() => {
    request.get('/courses/page', { params: { size: 100, status: 'OPEN' } }).then(res => {
      setCourses(res.data.records || [])
    })
  }, [])

  const handleCheck = async () => {
    if (!courseId) return
    setLoading(true)
    try {
      const res = await request.get('/ai/student/warning', { params: { studentId: bizId, courseId } })
      setResult(res.data)
    } catch (e) {} finally { setLoading(false) }
  }

  return (
    <div className="page-container">
      <Card title={<Space><SafetyCertificateOutlined /> AI 选课风险预警</Space>}>
        <Text type="secondary">选择课程进行 AI 风险检测：时间冲突、学分超标、挂科重修、冷门/爆满预警</Text>
        <Row gutter={16} style={{ marginTop: 16 }}>
          <Col span={16}>
            <Select
              style={{ width: '100%' }}
              placeholder="请选择要检测的课程"
              value={courseId}
              onChange={setCourseId}
              options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）· ${c.courseTime}`, value: c.courseId }))}
            />
          </Col>
          <Col span={8}>
            <Button type="primary" block icon={<WarningOutlined />} loading={loading} onClick={handleCheck}>AI 风险检测</Button>
          </Col>
        </Row>
      </Card>

      {result && (
        <Card title="检测结果" style={{ marginTop: 16 }}>
          {result.hasRisk ? (
            <>
              <Tag color={levelMap[result.riskLevel].color} style={{ fontSize: 16, padding: '4px 16px', marginBottom: 16 }}>
                {levelMap[result.riskLevel].text}
              </Tag>
              {result.warnings.map((w, i) => (
                <Alert
                  key={i}
                  type={result.riskLevel === 'HIGH' ? 'error' : result.riskLevel === 'MEDIUM' ? 'warning' : 'info'}
                  message={w}
                  showIcon
                  style={{ marginBottom: 8 }}
                />
              ))}
            </>
          ) : (
            <Alert type="success" message="未检测到风险，可以放心选课！" showIcon />
          )}
        </Card>
      )}
    </div>
  )
}
