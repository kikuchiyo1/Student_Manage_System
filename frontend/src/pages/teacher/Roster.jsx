import React, { useEffect, useState } from 'react'
import { Card, Table, Tag, Typography, Space, Select } from 'antd'
import { useSearchParams } from 'react-router-dom'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Text } = Typography

export default function TeacherRoster() {
  const [searchParams] = useSearchParams()
  const [courses, setCourses] = useState([])
  const [courseId, setCourseId] = useState(searchParams.get('courseId') ? Number(searchParams.get('courseId')) : null)
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  useEffect(() => {
    request.get(`/courses/teacher/${bizId}`).then(res => setCourses(res.data || []))
  }, [])

  const loadRoster = async (id) => {
    setCourseId(id)
    setLoading(true)
    try {
      const res = await request.get(`/selections/course/${id}`)
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => {
    if (courseId) loadRoster(courseId)
  }, [])

  const columns = [
    { title: '学号', dataIndex: 'studentNo', width: 120 },
    { title: '姓名', dataIndex: 'studentName', width: 100 },
    { title: '性别', dataIndex: 'gender', width: 70, align: 'center' },
    { title: '班级', dataIndex: 'className', width: 120 },
    { title: '学期', dataIndex: 'semester', width: 130 },
    { title: '状态', width: 90, align: 'center', render: (_, r) => {
      const map = { SELECTED: ['orange', '已选'], FINISHED: ['green', '已结课'], DROPPED: ['default', '已退选'] }
      return <Tag color={map[r.status][0]}>{map[r.status][1]}</Tag>
    }},
    { title: '成绩', width: 80, align: 'center', render: (_, r) => r.score ? <Text style={{ color: r.score >= 60 ? '#52c41a' : '#ff4d4f', fontWeight: 600 }}>{r.score}</Text> : '-' }
  ]

  return (
    <div className="page-container">
      <Card title="选课名单">
        <Space style={{ marginBottom: 16 }}>
          <Text>选择课程：</Text>
          <Select
            style={{ width: 300 }}
            placeholder="请选择课程"
            value={courseId}
            onChange={loadRoster}
            options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）`, value: c.courseId }))}
          />
          <Text type="secondary">共 {data.length} 人</Text>
        </Space>
        <Table dataSource={data} columns={columns} rowKey="selectionId" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
