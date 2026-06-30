import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Space, Input, Modal, Form, Select, message, Popconfirm, Tag } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons'
import request from '../../utils/request'

export default function AdminStudents() {
  const [data, setData] = useState([])
  const [classes, setClasses] = useState([])
  const [loading, setLoading] = useState(false)
  const [keyword, setKeyword] = useState('')
  const [classId, setClassId] = useState(null)
  const [modalOpen, setModalOpen] = useState(false)
  const [editId, setEditId] = useState(null)
  const [form] = Form.useForm()
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState({ current: 1, size: 10 })

  const loadData = async (p = page) => {
    setLoading(true)
    try {
      const res = await request.get('/students/page', { params: { current: p.current, size: p.size, keyword, classId } })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => {
    request.get('/classes').then(res => setClasses(res.data || []))
    loadData()
  }, [])

  const handleAdd = () => {
    setEditId(null)
    form.resetFields()
    setModalOpen(true)
  }

  const handleEdit = (record) => {
    setEditId(record.studentId)
    form.setFieldsValue(record)
    setModalOpen(true)
  }

  const handleDelete = async (id) => {
    try {
      await request.delete(`/students/${id}`)
      message.success('删除成功')
      loadData()
    } catch (e) {}
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      if (editId) {
        values.studentId = editId
        values.userId = data.find(d => d.studentId === editId)?.userId
        await request.put('/students', values)
        message.success('修改成功')
      } else {
        await request.post('/students', values)
        message.success('新增成功，已自动创建登录账号（账号=学号，密码123456）')
      }
      setModalOpen(false)
      loadData()
    } catch (e) {}
  }

  const columns = [
    { title: '学号', dataIndex: 'studentNo', width: 120 },
    { title: '姓名', dataIndex: 'name', width: 90 },
    { title: '性别', dataIndex: 'gender', width: 60, align: 'center' },
    { title: '班级', dataIndex: 'className', width: 110 },
    { title: '年级', dataIndex: 'grade', width: 90 },
    { title: '专业', dataIndex: 'major' },
    { title: '电话', dataIndex: 'phone', width: 130 },
    { title: '邮箱', dataIndex: 'email', width: 160 },
    {
      title: '操作', width: 140, align: 'center', fixed: 'right',
      render: (_, r) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(r)}>编辑</Button>
          <Popconfirm title="确定删除该学生吗？" onConfirm={() => handleDelete(r.studentId)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="学生管理">
        <Space style={{ marginBottom: 16 }}>
          <Input placeholder="搜索学号/姓名" value={keyword} onChange={e => setKeyword(e.target.value)} allowClear onPressEnter={() => loadData({ ...page, current: 1 })} />
          <Select placeholder="按班级筛选" allowClear style={{ width: 160 }} value={classId} onChange={v => setClassId(v)} options={classes.map(c => ({ label: c.className, value: c.classId }))} />
          <Button type="primary" icon={<SearchOutlined />} onClick={() => loadData({ ...page, current: 1 })}>查询</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增学生</Button>
        </Space>
        <Table dataSource={data} columns={columns} rowKey="studentId" loading={loading}
          scroll={{ x: 1100 }}
          pagination={{ current: page.current, pageSize: page.size, total, showTotal: t => `共 ${t} 条`,
            onChange: (current, size) => { setPage({ current, size }); loadData({ current, size }) } }}
        />
      </Card>

      <Modal title={editId ? '编辑学生' : '新增学生'} open={modalOpen} onOk={handleSubmit} onCancel={() => setModalOpen(false)} width={560}>
        <Form form={form} layout="vertical">
          <Form.Item name="studentNo" label="学号" rules={[{ required: true, message: '请输入学号' }]}><Input disabled={!!editId} /></Form.Item>
          <Form.Item name="name" label="姓名" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="gender" label="性别"><Select options={[{ label: '男', value: '男' }, { label: '女', value: '女' }]} /></Form.Item>
          <Form.Item name="classId" label="班级"><Select allowClear options={classes.map(c => ({ label: c.className, value: c.classId }))} /></Form.Item>
          <Form.Item name="grade" label="年级"><Input /></Form.Item>
          <Form.Item name="major" label="专业"><Input /></Form.Item>
          <Form.Item name="phone" label="电话"><Input /></Form.Item>
          <Form.Item name="email" label="邮箱"><Input /></Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
