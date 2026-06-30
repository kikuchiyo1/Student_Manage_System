import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Space, Input, Select, Modal, Form, InputNumber, message, Popconfirm, Tag } from 'antd'
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons'
import request from '../../utils/request'

const { TextArea } = Input

export default function AdminCourses() {
  const [data, setData] = useState([])
  const [teachers, setTeachers] = useState([])
  const [loading, setLoading] = useState(false)
  const [keyword, setKeyword] = useState('')
  const [status, setStatus] = useState(null)
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState({ current: 1, size: 10 })
  const [modalOpen, setModalOpen] = useState(false)
  const [editId, setEditId] = useState(null)
  const [form] = Form.useForm()

  const loadData = async (p = page) => {
    setLoading(true)
    try {
      const res = await request.get('/courses/page', { params: { current: p.current, size: p.size, keyword, status } })
      setData(res.data.records || [])
      setTotal(res.data.total || 0)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => {
    request.get('/teachers').then(res => setTeachers(res.data || []))
    loadData()
  }, [])

  const handleAdd = () => { setEditId(null); form.resetFields(); form.setFieldsValue({ credit: 3, difficulty: 3, capacity: 100, selectedCount: 0, status: 'OPEN' }); setModalOpen(true) }
  const handleEdit = (r) => { setEditId(r.courseId); form.setFieldsValue(r); setModalOpen(true) }
  const handleDelete = async (id) => { try { await request.delete(`/courses/${id}`); message.success('删除成功'); loadData() } catch (e) {} }

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields()
      if (editId) { values.courseId = editId; await request.put('/courses', values); message.success('修改成功') }
      else { await request.post('/courses', values); message.success('新增成功') }
      setModalOpen(false); loadData()
    } catch (e) {}
  }

  const columns = [
    { title: '课程编号', dataIndex: 'courseNo', width: 100 },
    { title: '课程名称', dataIndex: 'courseName' },
    { title: '学分', dataIndex: 'credit', width: 60, align: 'center' },
    { title: '任课教师', dataIndex: 'teacherName', width: 90 },
    { title: '上课时间', dataIndex: 'courseTime', width: 110 },
    { title: '难度', dataIndex: 'difficulty', width: 60, align: 'center' },
    { title: '选课人数', width: 100, align: 'center', render: (_, r) => `${r.selectedCount}/${r.capacity}` },
    { title: '状态', width: 80, align: 'center', render: (_, r) => <Tag color={r.status === 'OPEN' ? 'green' : 'default'}>{r.status === 'OPEN' ? '开放' : '关闭'}</Tag> },
    {
      title: '操作', width: 140, align: 'center', fixed: 'right',
      render: (_, r) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(r)}>编辑</Button>
          <Popconfirm title="确定删除该课程吗？" onConfirm={() => handleDelete(r.courseId)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="课程管理">
        <Space style={{ marginBottom: 16 }}>
          <Input placeholder="搜索课程编号/名称" value={keyword} onChange={e => setKeyword(e.target.value)} allowClear onPressEnter={() => loadData({ ...page, current: 1 })} />
          <Select placeholder="状态" allowClear style={{ width: 120 }} value={status} onChange={setStatus} options={[{ label: '开放', value: 'OPEN' }, { label: '关闭', value: 'CLOSED' }]} />
          <Button type="primary" icon={<SearchOutlined />} onClick={() => loadData({ ...page, current: 1 })}>查询</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增课程</Button>
        </Space>
        <Table dataSource={data} columns={columns} rowKey="courseId" loading={loading} scroll={{ x: 1000 }}
          pagination={{ current: page.current, pageSize: page.size, total, showTotal: t => `共 ${t} 条`,
            onChange: (current, size) => { setPage({ current, size }); loadData({ current, size }) } }}
        />
      </Card>
      <Modal title={editId ? '编辑课程' : '新增课程'} open={modalOpen} onOk={handleSubmit} onCancel={() => setModalOpen(false)} width={640}>
        <Form form={form} layout="vertical">
          <Space style={{ display: 'flex' }}>
            <Form.Item name="courseNo" label="课程编号" rules={[{ required: true }]} style={{ width: 180 }}><Input /></Form.Item>
            <Form.Item name="courseName" label="课程名称" rules={[{ required: true }]} style={{ width: 400 }}><Input /></Form.Item>
          </Space>
          <Space style={{ display: 'flex' }}>
            <Form.Item name="credit" label="学分" rules={[{ required: true }]} style={{ width: 120 }}><InputNumber min={0.5} max={10} step={0.5} style={{ width: '100%' }} /></Form.Item>
            <Form.Item name="hours" label="学时" style={{ width: 120 }}><InputNumber min={0} style={{ width: '100%' }} /></Form.Item>
            <Form.Item name="difficulty" label="难度(1-5)" style={{ width: 120 }}><InputNumber min={1} max={5} style={{ width: '100%' }} /></Form.Item>
            <Form.Item name="capacity" label="容量" style={{ width: 120 }}><InputNumber min={1} style={{ width: '100%' }} /></Form.Item>
          </Space>
          <Form.Item name="teacherId" label="任课教师"><Select allowClear options={teachers.map(t => ({ label: `${t.name}（${t.teacherNo}）`, value: t.teacherId }))} /></Form.Item>
          <Space style={{ display: 'flex' }}>
            <Form.Item name="courseTime" label="上课时间" style={{ width: 200 }}><Input placeholder="如：周一3-4节" /></Form.Item>
            <Form.Item name="location" label="上课地点" style={{ width: 200 }}><Input /></Form.Item>
            <Form.Item name="status" label="状态" style={{ width: 120 }}><Select options={[{ label: '开放', value: 'OPEN' }, { label: '关闭', value: 'CLOSED' }]} /></Form.Item>
          </Space>
          <Form.Item name="semester" label="学期"><Input placeholder="如：2024-2025-2" /></Form.Item>
          <Form.Item name="description" label="课程简介"><TextArea rows={2} /></Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
