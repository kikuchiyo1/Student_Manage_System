import React, { useState } from 'react'
import { Card, Form, Input, Button, message, Typography } from 'antd'
import { UserOutlined, LockOutlined, RobotOutlined } from '@ant-design/icons'
import { useNavigate } from 'react-router-dom'
import request from '../utils/request'
import { setToken, setUser } from '../utils/auth'

const { Title, Text } = Typography

export default function Login() {
  const [loading, setLoading] = useState(false)
  const navigate = useNavigate()

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const res = await request.post('/login', values)
      const data = res.data
      setToken(data.token)
      setUser({
        userId: data.userId,
        username: data.username,
        realName: data.realName,
        role: data.role,
        bizId: data.bizId,
        menus: data.menus
      })
      message.success('登录成功')
      // 按角色跳转首页
      const home = {
        ADMIN: '/admin/dashboard',
        TEACHER: '/teacher/dashboard',
        STUDENT: '/student/dashboard'
      }
      navigate(home[data.role] || '/login')
    } catch (e) {
      // 错误已由拦截器提示
    } finally {
      setLoading(false)
    }
  }

  return (
    <div style={{
      height: '100vh',
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
    }}>
      <Card style={{ width: 420, boxShadow: '0 8px 24px rgba(0,0,0,0.15)' }}>
        <div style={{ textAlign: 'center', marginBottom: 24 }}>
          <RobotOutlined style={{ fontSize: 48, color: '#1677ff' }} />
          <Title level={3} style={{ marginTop: 12, marginBottom: 4 }}>学生选课管理系统</Title>
          <Text type="secondary">适配 openGauss · 集成 AI 智能功能</Text>
        </div>
        <Form onFinish={onFinish} size="large" initialValues={{ username: 'admin', password: '123456' }}>
          <Form.Item name="username" rules={[{ required: true, message: '请输入用户名' }]}>
            <Input prefix={<UserOutlined />} placeholder="用户名" />
          </Form.Item>
          <Form.Item name="password" rules={[{ required: true, message: '请输入密码' }]}>
            <Input.Password prefix={<LockOutlined />} placeholder="密码" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" block loading={loading}>登录</Button>
          </Form.Item>
        </Form>
        <Card size="small" style={{ background: '#f6f8fa' }}>
          <Text strong>测试账号（密码均为 123456）：</Text><br />
          <Text type="secondary">管理员 admin ｜ 教师 teacher1/2/3 ｜ 学生 student1~6</Text>
        </Card>
      </Card>
    </div>
  )
}
