import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Space, Modal, Form, Input, Select, message, Popconfirm } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import request from '../../utils/request'

export default function AdminTeachers() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [editId, setEditId] = useState(null)
  const [form] = Form.useForm()

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get('/teachers')
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const handleAdd = () => { setEditId(null); form.resetFields(); setModalOpen(true) }
  const handleEdit = (r) => { setEditId(r.teacherId); form.setFieldsValue(r); setModalOpen(true) }

  const handleDelete = async (id) => {
    try { await request.delete(`/teachers/${id}`); message.success('删除成功'); loadData() } catch (e) {}
  }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      if (editId) {
        values.teacherId = editId
        values.userId = data.find(d => d.teacherId === editId)?.userId
        await request.put('/teachers', values)
        message.success('修改成功')
      } else {
        await request.post('/teachers', values)
        message.success('新增成功，已自动创建登录账号（账号=工号，密码123456）')
      }
      setModalOpen(false); loadData()
    } catch (e) {}
  }

  const columns = [
    { title: '工号', dataIndex: 'teacherNo', width: 100 },
    { title: '姓名', dataIndex: 'name', width: 90 },
    { title: '性别', dataIndex: 'gender', width: 60, align: 'center' },
    { title: '院系', dataIndex: 'department', width: 120 },
    { title: '职称', dataIndex: 'title', width: 100 },
    { title: '电话', dataIndex: 'phone', width: 130 },
    { title: '邮箱', dataIndex: 'email' },
    {
      title: '操作', width: 140, align: 'center',
      render: (_, r) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(r)}>编辑</Button>
          <Popconfirm title="确定删除该教师吗？" onConfirm={() => handleDelete(r.teacherId)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="教师管理" extra={<Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增教师</Button>}>
        <Table dataSource={data} columns={columns} rowKey="teacherId" loading={loading} pagination={false} />
      </Card>
      <Modal title={editId ? '编辑教师' : '新增教师'} open={modalOpen} onOk={handleSubmit} onCancel={() => setModalOpen(false)} width={560}>
        <Form form={form} layout="vertical">
          <Form.Item name="teacherNo" label="工号" rules={[{ required: true }]}><Input disabled={!!editId} /></Form.Item>
          <Form.Item name="name" label="姓名" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="gender" label="性别"><Select options={[{ label: '男', value: '男' }, { label: '女', value: '女' }]} /></Form.Item>
          <Form.Item name="department" label="院系"><Input /></Form.Item>
          <Form.Item name="title" label="职称"><Input /></Form.Item>
          <Form.Item name="phone" label="电话"><Input /></Form.Item>
          <Form.Item name="email" label="邮箱"><Input /></Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
