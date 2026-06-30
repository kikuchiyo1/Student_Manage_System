import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Typography } from 'antd'
import { TeamOutlined, SolutionOutlined, BookOutlined, CheckCircleOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import request from '../../utils/request'
import { getUser } from '../../utils/auth'

const { Title } = Typography

export default function AdminDashboard() {
  const [stats, setStats] = useState({})
  const navigate = useNavigate()
  const user = getUser()

  useEffect(() => {
    request.get('/statistics/overview').then(res => setStats(res.data || {}))
  }, [])

  const cards = [
    { title: '学生总数', value: stats.studentCount, icon: <TeamOutlined />, color: '#1677ff', path: '/admin/students' },
    { title: '教师总数', value: stats.teacherCount, icon: <SolutionOutlined />, color: '#52c41a', path: '/admin/teachers' },
    { title: '课程总数', value: stats.courseCount, icon: <BookOutlined />, color: '#faad14', path: '/admin/courses' },
    { title: '选课记录', value: stats.selectionCount, icon: <CheckCircleOutlined />, color: '#722ed1', path: '/admin/statistics' }
  ]

  return (
    <div className="page-container">
      <Card className="mb-16">
        <Title level={4}>系统管理控制台 · 欢迎 {user?.realName}</Title>
        <p style={{ color: '#888' }}>学生选课管理系统（适配 openGauss）· 集成 AI 数据运维与智能管控</p>
      </Card>
      <Row gutter={16}>
        {cards.map(c => (
          <Col span={6} key={c.title}>
            <Card hoverable onClick={() => navigate(c.path)}>
              <Statistic title={c.title} value={c.value || 0} prefix={c.icon} valueStyle={{ color: c.color }} />
            </Card>
          </Col>
        ))}
      </Row>
    </div>
  )
}
