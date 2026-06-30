import React, { useEffect, useState } from 'react'
import { Card, Table, Tag, Button, Space } from 'antd'
import { useNavigate } from 'react-router-dom'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

export default function TeacherCourses() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()
  const navigate = useNavigate()

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get(`/courses/teacher/${bizId}`)
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const columns = [
    { title: '课程编号', dataIndex: 'courseNo', width: 100 },
    { title: '课程名称', dataIndex: 'courseName' },
    { title: '学分', dataIndex: 'credit', width: 70, align: 'center' },
    { title: '上课时间', dataIndex: 'courseTime', width: 120 },
    { title: '难度', dataIndex: 'difficulty', width: 70, align: 'center' },
    { title: '选课人数', width: 100, align: 'center', render: (_, r) => `${r.selectedCount}/${r.capacity}` },
    { title: '状态', width: 90, align: 'center', render: (_, r) => <Tag color={r.status === 'OPEN' ? 'green' : 'default'}>{r.status === 'OPEN' ? '开放' : '关闭'}</Tag> },
    {
      title: '操作', width: 260, align: 'center',
      render: (_, r) => (
        <Space>
          <Button size="small" onClick={() => navigate(`/teacher/roster?courseId=${r.courseId}`)}>选课名单</Button>
          <Button size="small" type="primary" onClick={() => navigate(`/teacher/score?courseId=${r.courseId}`)}>成绩录入</Button>
          <Button size="small" onClick={() => navigate(`/teacher/ai-analysis?courseId=${r.courseId}`)}>AI学情</Button>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="我的授课课程">
        <Table dataSource={data} columns={columns} rowKey="courseId" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
