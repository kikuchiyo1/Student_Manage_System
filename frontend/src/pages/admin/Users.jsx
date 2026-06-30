import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Space, Input, Select, Tag, message, Popconfirm, Modal, Form } from 'antd'
import { ReloadOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const ROLE_TEXT = { ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }

export default function AdminUsers() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [keyword, setKeyword] = useState('')
  const [role, setRole] = useState(null)
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState({ current: 1, size: 10 })
  const [resetUser, setResetUser] = useState(null)
  const [form] = Form.useForm()

  const loadData = async (p = page) => {
    setLoading(true)
    try {
      const res = await request.get('/users/page', { params: { current: p.current, size: p.size, keyword, role } })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const handleToggleStatus = async (record) => {
    try {
      const newStatus = record.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
      await request.put('/users/status', { userId: record.userId, status: newStatus })
      message.success(newStatus === 'ACTIVE' ? '已启用' : '已禁用')
      loadData()
    } catch (e) {}
  }

  const handleReset = async () => {
    try {
      const values = await form.validateFields()
      await request.put('/users/reset-password', { userId: resetUser.userId, password: values.password })
      message.success('密码重置成功')
      setResetUser(null)
    } catch (e) {}
  }

  const columns = [
    { title: '用户名', dataIndex: 'username', width: 120 },
    { title: '真实姓名', dataIndex: 'realName', width: 100 },
    { title: '角色', dataIndex: 'role', width: 90, align: 'center', render: v => <Tag color={v === 'ADMIN' ? 'red' : v === 'TEACHER' ? 'blue' : 'green'}>{ROLE_TEXT[v]}</Tag> },
    { title: '状态', dataIndex: 'status', width: 90, align: 'center', render: v => <Tag color={v === 'ACTIVE' ? 'green' : 'default'}>{v === 'ACTIVE' ? '正常' : '禁用'}</Tag> },
    { title: '创建时间', dataIndex: 'createTime', width: 170 },
    {
      title: '操作', width: 180, align: 'center',
      render: (_, r) => (
        <Space>
          <Button type="link" size="small" icon={<ReloadOutlined />} onClick={() => { setResetUser(r); form.setFieldsValue({ password: '123456' }) }}>重置密码</Button>
          <Popconfirm title={r.status === 'ACTIVE' ? '确定禁用该账号吗？' : '确定启用该账号吗？'} onConfirm={() => handleToggleStatus(r)}>
            <Button type="link" size="small" danger={r.status === 'ACTIVE'}>{r.status === 'ACTIVE' ? '禁用' : '启用'}</Button>
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="用户账号管理">
        <Space style={{ marginBottom: 16 }}>
          <Input placeholder="搜索用户名/姓名" value={keyword} onChange={e => setKeyword(e.target.value)} allowClear onPressEnter={() => loadData({ ...page, current: 1 })} />
          <Select placeholder="按角色筛选" allowClear style={{ width: 140 }} value={role} onChange={setRole}
            options={[{ label: '管理员', value: 'ADMIN' }, { label: '教师', value: 'TEACHER' }, { label: '学生', value: 'STUDENT' }]} />
          <Button type="primary" onClick={() => loadData({ ...page, current: 1 })}>查询</Button>
        </Space>
        <Table dataSource={data} columns={columns} rowKey="userId" loading={loading}
          pagination={{ current: page.current, pageSize: page.size, total, showTotal: t => `共 ${t} 条`,
            onChange: (current, size) => { setPage({ current, size }); loadData({ current, size }) } }}
        />
      </Card>
      <Modal title={`重置密码 - ${resetUser?.username}`} open={!!resetUser} onOk={handleReset} onCancel={() => setResetUser(null)}>
        <Form form={form} layout="vertical">
          <Form.Item name="password" label="新密码" rules={[{ required: true }]}>
            <Input.Password placeholder="请输入新密码" />
          </Form.Item>
          <p style={{ color: '#888' }}>默认重置为 123456</p>
        </Form>
      </Modal>
    </div>
  )
}
