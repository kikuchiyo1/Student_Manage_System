import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Space, Modal, Form, Input, message, Popconfirm } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons'
import request from '../../utils/request'

export default function AdminClasses() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [modalOpen, setModalOpen] = useState(false)
  const [editId, setEditId] = useState(null)
  const [form] = Form.useForm()

  const loadData = async () => {
    setLoading(true)
    try { const res = await request.get('/classes'); setData(res.data || []) } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const handleAdd = () => { setEditId(null); form.resetFields(); setModalOpen(true) }
  const handleEdit = (r) => { setEditId(r.classId); form.setFieldsValue(r); setModalOpen(true) }
  const handleDelete = async (id) => { try { await request.delete(`/classes/${id}`); message.success('删除成功'); loadData() } catch (e) {} }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      if (editId) { values.classId = editId; await request.put('/classes', values); message.success('修改成功') }
      else { await request.post('/classes', values); message.success('新增成功') }
      setModalOpen(false); loadData()
    } catch (e) {}
  }

  const columns = [
    { title: '班级名称', dataIndex: 'className', width: 140 },
    { title: '年级', dataIndex: 'grade', width: 100 },
    { title: '专业', dataIndex: 'major' },
    { title: '所属院系', dataIndex: 'department' },
    {
      title: '操作', width: 140, align: 'center',
      render: (_, r) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(r)}>编辑</Button>
          <Popconfirm title="确定删除该班级吗？" onConfirm={() => handleDelete(r.classId)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="班级管理" extra={<Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增班级</Button>}>
        <Table dataSource={data} columns={columns} rowKey="classId" loading={loading} pagination={false} />
      </Card>
      <Modal title={editId ? '编辑班级' : '新增班级'} open={modalOpen} onOk={handleSubmit} onCancel={() => setModalOpen(false)}>
        <Form form={form} layout="vertical">
          <Form.Item name="className" label="班级名称" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="grade" label="年级"><Input /></Form.Item>
          <Form.Item name="major" label="专业"><Input /></Form.Item>
          <Form.Item name="department" label="所属院系"><Input /></Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
