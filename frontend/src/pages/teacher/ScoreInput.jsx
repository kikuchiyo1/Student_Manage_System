import React, { useEffect, useState } from 'react'
import { Card, Table, Select, InputNumber, Button, Space, message, Tag, Typography } from 'antd'
import { SaveOutlined, SafetyOutlined } from '@ant-design/icons'
import { useSearchParams, useNavigate } from 'react-router-dom'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Text } = Typography

export default function TeacherScoreInput() {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const [courses, setCourses] = useState([])
  const [courseId, setCourseId] = useState(searchParams.get('courseId') ? Number(searchParams.get('courseId')) : null)
  const [data, setData] = useState([])
  const [scores, setScores] = useState({})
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
      const list = res.data || []
      setData(list)
      const map = {}
      list.forEach(s => { if (s.score !== null && s.score !== undefined) map[s.selectionId] = s.score })
      setScores(map)
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { if (courseId) loadRoster(courseId) }, [])

  // 单条保存
  const handleSaveOne = async (selectionId) => {
    const score = scores[selectionId]
    if (score === undefined || score === null) { message.warning('请输入成绩'); return }
    try {
      await request.post('/scores/input', { selectionId, score: Number(score) })
      message.success('成绩保存成功')
      loadRoster(courseId)
    } catch (e) {}
  }

  // 批量保存
  const handleSaveBatch = async () => {
    const ids = []
    const vals = []
    data.forEach(s => {
      if (scores[s.selectionId] !== undefined && scores[s.selectionId] !== null && scores[s.selectionId] !== '') {
        ids.push(s.selectionId)
        vals.push(Number(scores[s.selectionId]))
      }
    })
    if (ids.length === 0) { message.warning('没有可保存的成绩'); return }
    try {
      await request.post('/scores/batch', { selectionIds: ids, scores: vals })
      message.success(`成功保存 ${ids.length} 条成绩`)
      loadRoster(courseId)
    } catch (e) {}
  }

  const columns = [
    { title: '学号', dataIndex: 'studentNo', width: 120 },
    { title: '姓名', dataIndex: 'studentName', width: 100 },
    { title: '班级', dataIndex: 'className', width: 120 },
    { title: '状态', width: 90, align: 'center', render: (_, r) => <Tag color={r.status === 'FINISHED' ? 'green' : 'orange'}>{r.status === 'FINISHED' ? '已结课' : '已选'}</Tag> },
    {
      title: '成绩', width: 160, align: 'center',
      render: (_, r) => (
        <InputNumber
          min={0} max={100} precision={1}
          value={scores[r.selectionId]}
          onChange={v => setScores({ ...scores, [r.selectionId]: v })}
          placeholder="0-100"
        />
      )
    },
    {
      title: '操作', width: 100, align: 'center',
      render: (_, r) => <Button size="small" type="link" icon={<SaveOutlined />} onClick={() => handleSaveOne(r.selectionId)}>保存</Button>
    }
  ]

  return (
    <div className="page-container">
      <Card title="成绩录入">
        <Space style={{ marginBottom: 16 }}>
          <Text>选择课程：</Text>
          <Select
            style={{ width: 300 }}
            placeholder="请选择课程"
            value={courseId}
            onChange={loadRoster}
            options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）`, value: c.courseId }))}
          />
          <Button type="primary" icon={<SaveOutlined />} disabled={!courseId} onClick={handleSaveBatch}>批量保存</Button>
          <Button icon={<SafetyOutlined />} disabled={!courseId} onClick={() => navigate(`/teacher/ai-score-check?courseId=${courseId}`)}>AI成绩校验</Button>
        </Space>
        <Table dataSource={data} columns={columns} rowKey="selectionId" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
