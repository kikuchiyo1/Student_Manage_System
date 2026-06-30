import React, { useState } from 'react'
import { Layout, Menu, Dropdown, Avatar, Space, Typography, theme } from 'antd'
import { LogoutOutlined, RobotOutlined, MessageOutlined } from '@ant-design/icons'
import { useNavigate, useLocation, Outlet, Navigate } from 'react-router-dom'
import { getUser, removeToken, getRole } from '../utils/auth'
import { renderIcon } from '../utils/icons'
import QaChat from '../components/QaChat'

const { Header, Sider, Content } = Layout
const { Text } = Typography

// 角色中文名
const ROLE_NAME = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }
// 角色对应首页
const ROLE_HOME = {
  ADMIN: '/admin/dashboard',
  TEACHER: '/teacher/dashboard',
  STUDENT: '/student/dashboard'
}

export default function MainLayout({ role }) {
  const [collapsed, setCollapsed] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const user = getUser()
  const currentRole = getRole()
  const { token: themeToken } = theme.useToken()

  // 未登录或角色不符，跳转登录
  if (!user || !currentRole) {
    return <Navigate to="/login" replace />
  }
  if (role && currentRole !== role) {
    return <Navigate to={ROLE_HOME[currentRole]} replace />
  }

  // 从登录返回的菜单构建侧边栏
  const menus = user.menus || []
  const menuItems = menus.map(m => ({
    key: m.path,
    icon: renderIcon(m.icon),
    label: m.menuName
  }))

  const handleLogout = () => {
    removeToken()
    navigate('/login')
  }

  const userMenu = {
    items: [{ key: 'logout', icon: <LogoutOutlined />, label: '退出登录', onClick: handleLogout }]
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible collapsed={collapsed} onCollapse={setCollapsed} theme="light">
        <div style={{
          height: 56, display: 'flex', alignItems: 'center', justifyContent: 'center',
          color: '#1677ff', fontWeight: 700, fontSize: collapsed ? 16 : 15,
          borderBottom: '1px solid #f0f0f0'
        }}>
          {collapsed ? <RobotOutlined /> : '📚 选课管理系统'}
        </div>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
          style={{ borderRight: 0 }}
        />
      </Sider>
      <Layout>
        <Header style={{
          background: '#fff', padding: '0 24px',
          display: 'flex', justifyContent: 'space-between', alignItems: 'center',
          boxShadow: '0 1px 4px rgba(0,21,41,0.08)'
        }}>
          <Text strong>{ROLE_NAME[currentRole]}工作台</Text>
          <Dropdown menu={userMenu}>
            <Space style={{ cursor: 'pointer' }}>
              <Avatar style={{ backgroundColor: '#1677ff' }} icon={<UserOutlined />} />
              <Text>{user.realName}（{user.username}）</Text>
            </Space>
          </Dropdown>
        </Header>
        <Content style={{ margin: 0, background: '#f0f2f5', overflow: 'auto' }}>
          <Outlet />
        </Content>
      </Layout>
      {/* 智能问答助手悬浮组件 */}
      <QaChat role={currentRole} />
    </Layout>
  )
}
