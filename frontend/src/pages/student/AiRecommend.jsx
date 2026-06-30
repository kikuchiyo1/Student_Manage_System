import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Tag, Typography, Button, Spin, Empty, Space, message } from 'antd'
import { StarOutlined, FireOutlined, ThunderboltOutlined } from '@ant-design/icons'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Title, Text, Paragraph } = Typography

const levelColor = { '强烈推荐': 'red', '推荐': 'orange', '可考虑': 'blue', '一般': 'default' }

export default function AiRecommend() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get(`/ai/student/recommend/${bizId}`)
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const handleSelect = async (courseId) => {
    try {
      const warnRes = await request.get('/ai/student/warning', { params: { studentId: bizId, courseId } })
      if (warnRes.data.hasRisk && warnRes.data.riskLevel === 'HIGH') {
        message.warning('存在高风险，无法选课：' + warnRes.data.warnings[0])
        return
      }
      await request.post('/selections/select', { studentId: bizId, courseId })
      message.success('选课成功！')
      loadData()
    } catch (e) {}
  }

  return (
    <div className="page-container">
      <Card title={<Space><ThunderboltOutlined /> AI 智能课程推荐</Space>}>
        <Text type="secondary">基于您已修课程成绩、学业水平、选课热度智能推荐，解决选课盲目问题</Text>
      </Card>
      <Spin spinning={loading}>
        {data.length === 0 && !loading ? <Empty description="暂无推荐课程" style={{ marginTop: 60 }} /> : (
          <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
            {data.map((item, idx) => (
              <Col span={12} key={item.courseId}>
                <Card hoverable>
                  <Row justify="space-between" align="middle">
                    <Col>
                      <Title level={5} style={{ marginBottom: 0 }}>
                        <FireOutlined style={{ color: '#fa541c' }} /> {item.courseName}
                      </Title>
                      <Text type="secondary">{item.courseNo} · {item.credit}学分 · 难度{item.difficulty}/5 · {item.courseTime}</Text>
                    </Col>
                    <Col>
                      <Tag color={levelColor[item.recommendLevel] || 'blue'} style={{ fontSize: 14, padding: '4px 12px' }}>
                        {item.recommendLevel}
                      </Tag>
                    </Col>
                  </Row>
                  <div style={{ marginTop: 12 }}>
                    <Text strong style={{ color: '#faad14', fontSize: 18 }}>
                      {'★'.repeat(Math.round(item.recommendScore / 20))}
                    </Text>
                    <Text type="secondary"> 推荐分 {item.recommendScore}</Text>
                    <Text type="secondary" style={{ marginLeft: 16 }}>已选 {item.selectedCount}/{item.capacity}</Text>
                  </div>
                  <div style={{ marginTop: 12, background: '#f6f8fa', padding: 12, borderRadius: 6 }}>
                    <Text strong>推荐理由：</Text>
                    <ul style={{ margin: '8px 0 0 16px' }}>
                      {item.reasons && item.reasons.map((r, i) => <li key={i}>{r}</li>)}
                    </ul>
                  </div>
                  <Button type="primary" block style={{ marginTop: 12 }} onClick={() => handleSelect(item.courseId)}>
                    一键选课
                  </Button>
                </Card>
              </Col>
            ))}
          </Row>
        )}
      </Spin>
    </div>
  )
}
