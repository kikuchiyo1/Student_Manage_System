import React, { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic, Typography } from 'antd'
import { BookOutlined, TeamOutlined, EditOutlined, RobotOutlined } from '@ant-design/icons'
import request from '../../utils/request'
import { getBizId, getUser } from '../../utils/auth'

const { Title } = Typography

export default function TeacherDashboard() {
  const [stats, setStats] = useState({ courseCount: 0, studentCount: 0, pendingCount: 0 })
  const bizId = getBizId()
  const user = getUser()

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      const res = await request.get(`/courses/teacher/${bizId}`)
      const courses = res.data || []
      let totalStudents = 0
      let pending = 0
      for (const c of courses) {
        const selRes = await request.get(`/selections/course/${c.courseId}`)
        const list = selRes.data || []
        totalStudents += list.filter(s => s.status === 'SELECTED').length
        pending += list.filter(s => s.status === 'SELECTED').length
      }
      setStats({ courseCount: courses.length, studentCount: totalStudents, pendingCount: pending })
    } catch (e) {}
  }

  return (
    <div className="page-container">
      <Card className="mb-16">
        <Title level={4}>您好，{user?.realName}老师！欢迎进入教师工作台</Title>
        <p style={{ color: '#888' }}>管理授课课程、录入成绩，AI 助您智能分析学情</p>
      </Card>
      <Row gutter={16}>
        <Col span={6}><Card className="stat-card"><Statistic title="授课课程" value={stats.courseCount} prefix={<BookOutlined />} /></Card></Col>
        <Col span={6}><Card className="stat-card"><Statistic title="选课学生" value={stats.studentCount} prefix={<TeamOutlined />} valueStyle={{ color: '#52c41a' }} /></Card></Col>
        <Col span={6}><Card className="stat-card"><Statistic title="待录成绩" value={stats.pendingCount} prefix={<EditOutlined />} valueStyle={{ color: '#faad14' }} /></Card></Col>
        <Col span={6}><Card className="stat-card"><Statistic title="AI功能" value={3} prefix={<RobotOutlined />} valueStyle={{ color: '#722ed1' }} /></Card></Col>
      </Row>
    </div>
  )
}
