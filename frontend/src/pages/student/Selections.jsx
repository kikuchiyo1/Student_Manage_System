import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Tag, Tabs, message, Popconfirm, Space } from 'antd'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

export default function StudentSelections() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get(`/selections/student/${bizId}`)
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const handleDrop = async (selectionId) => {
    try {
      await request.post('/selections/drop', { selectionId })
      message.success('退选成功')
      loadData()
    } catch (e) {}
  }

  const statusTag = { SELECTED: 'orange', FINISHED: 'green', DROPPED: 'default' }
  const statusText = { SELECTED: '已选', FINISHED: '已结课', DROPPED: '已退选' }

  const columns = [
    { title: '课程编号', dataIndex: 'courseNo', width: 100 },
    { title: '课程名称', dataIndex: 'courseName' },
    { title: '学分', dataIndex: 'credit', width: 70, align: 'center' },
    { title: '任课教师', dataIndex: 'teacherName', width: 100 },
    { title: '上课时间', dataIndex: 'courseTime', width: 120 },
    { title: '学期', dataIndex: 'semester', width: 130 },
    {
      title: '状态', width: 90, align: 'center',
      render: (_, r) => <Tag color={statusTag[r.status]}>{statusText[r.status]}</Tag>
    },
    {
      title: '成绩', width: 80, align: 'center',
      render: (_, r) => r.score ? <span style={{ color: r.score >= 60 ? '#52c41a' : '#ff4d4f', fontWeight: 600 }}>{r.score}</span> : '-'
    },
    {
      title: '操作', width: 90, align: 'center',
      render: (_, r) => r.status === 'SELECTED' ? (
        <Popconfirm title="确定退选该课程吗？" onConfirm={() => handleDrop(r.selectionId)}>
          <Button danger size="small">退选</Button>
        </Popconfirm>
      ) : '-'
    }
  ]

  const selected = data.filter(d => d.status === 'SELECTED')
  const finished = data.filter(d => d.status === 'FINISHED')

  return (
    <div className="page-container">
      <Card>
        <Tabs defaultActiveKey="selected" items={[
          { key: 'selected', label: `当前选课（${selected.length}）`, children: <Table dataSource={selected} columns={columns} rowKey="selectionId" loading={loading} pagination={false} /> },
          { key: 'finished', label: `已结课（${finished.length}）`, children: <Table dataSource={finished} columns={columns} rowKey="selectionId" loading={loading} pagination={false} /> }
        ]} />
      </Card>
    </div>
  )
}
