import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Typography, Space, Button } from 'antd'
import { BookOutlined, CheckCircleOutlined, TrophyOutlined, StarOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import request from '../../utils/request'
import { getBizId, getUser } from '../../utils/auth'

const { Title } = Typography

export default function StudentDashboard() {
  const [stats, setStats] = useState({ courseCount: 0, selectedCount: 0, totalCredit: 0, avgScore: 0 })
  const navigate = useNavigate()
  const bizId = getBizId()
  const user = getUser()

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      // 开放课程数
      const courseRes = await request.get('/courses/page', { params: { size: 1, status: 'OPEN' } })
      // 我的选课
      const selRes = await request.get(`/selections/student/${bizId}`)
      const selections = selRes.data || []
      const selected = selections.filter(s => s.status === 'SELECTED')
      const finished = selections.filter(s => s.status === 'FINISHED' && s.score !== null)
      const totalCredit = finished.reduce((sum, s) => sum + (s.credit || 0), 0)
      const avgScore = finished.length > 0
        ? (finished.reduce((sum, s) => sum + Number(s.score), 0) / finished.length).toFixed(1)
        : 0
      setStats({
        courseCount: courseRes.data.total || 0,
        selectedCount: selected.length,
        totalCredit: totalCredit.toFixed(1),
        avgScore
      })
    } catch (e) {}
  }

  const shortcuts = [
    { title: '课程浏览', path: '/student/courses', icon: <BookOutlined />, color: '#1677ff' },
    { title: '我的选课', path: '/student/selections', icon: <CheckCircleOutlined />, color: '#52c41a' },
    { title: '我的成绩', path: '/student/scores', icon: <TrophyOutlined />, color: '#faad14' },
    { title: 'AI课程推荐', path: '/student/ai-recommend', icon: <StarOutlined />, color: '#722ed1' }
  ]

  return (
    <div className="page-container">
      <Card className="mb-16">
        <Title level={4}>你好，{user?.realName}！欢迎使用学生选课管理系统</Title>
        <p style={{ color: '#888' }}>适配 openGauss 数据库 · 集成 AI 智能选课辅助功能</p>
      </Card>
      <Row gutter={16} className="mb-16">
        <Col span={6}>
          <Card className="stat-card"><Statistic title="可选课程" value={stats.courseCount} prefix={<BookOutlined />} /></Card>
        </Col>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="当前已选" value={stats.selectedCount} prefix={<CheckCircleOutlined />} valueStyle={{ color: '#52c41a' }} /></Card>
        </Col>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="已修学分" value={stats.totalCredit} prefix={<TrophyOutlined />} valueStyle={{ color: '#faad14' }} /></Card>
        </Col>
        <Col span={6}>
          <Card className="stat-card"><Statistic title="平均分" value={stats.avgScore} prefix={<StarOutlined />} valueStyle={{ color: '#722ed1' }} /></Card>
        </Col>
      </Row>
      <Card title="快捷入口">
        <Row gutter={16}>
          {shortcuts.map(s => (
            <Col span={6} key={s.path}>
              <Card hoverable onClick={() => navigate(s.path)} style={{ textAlign: 'center' }}>
                <div style={{ fontSize: 32, color: s.color }}>{s.icon}</div>
                <p style={{ marginTop: 8 }}>{s.title}</p>
              </Card>
            </Col>
          ))}
        </Row>
      </Card>
    </div>
  )
}
