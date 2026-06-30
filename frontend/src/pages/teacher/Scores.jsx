import React, { useEffect, useState } from 'react'
import { Card, Table, Select, Button, Space, Tag, Typography, Row, Col, Statistic, message } from 'antd'
import { DownloadOutlined } from '@ant-design/icons'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Text } = Typography

export default function TeacherScores() {
  const [courses, setCourses] = useState([])
  const [courseId, setCourseId] = useState(null)
  const [data, setData] = useState([])
  const [stat, setStat] = useState(null)
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  useEffect(() => {
    request.get(`/courses/teacher/${bizId}`).then(res => setCourses(res.data || []))
  }, [])

  const load = async (id) => {
    setCourseId(id)
    setLoading(true)
    try {
      const [listRes, statRes] = await Promise.all([
        request.get(`/scores/course/${id}`),
        request.get(`/scores/stat/${id}`)
      ])
      setData(listRes.data || [])
      setStat(statRes.data)
    } catch (e) {} finally { setLoading(false) }
  }

  const handleExport = () => {
    const rows = [['学号', '姓名', '班级', '成绩', '结果']]
    data.filter(d => d.score).forEach(r => rows.push([r.studentNo, r.studentName, r.className, r.score, r.score >= 60 ? '通过' : '挂科']))
    const csv = '\uFEFF' + rows.map(r => r.join(',')).join('\n')
    const blob = new Blob([csv], { type: 'text/csv' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = '成绩报表.csv'
    link.click()
    message.success('导出成功')
  }

  const columns = [
    { title: '学号', dataIndex: 'studentNo', width: 120 },
    { title: '姓名', dataIndex: 'studentName', width: 100 },
    { title: '班级', dataIndex: 'className', width: 120 },
    { title: '成绩', width: 90, align: 'center', render: (_, r) => r.score ? <Text style={{ color: r.score >= 60 ? '#52c41a' : '#ff4d4f', fontWeight: 600 }}>{r.score}</Text> : '-' },
    { title: '结果', width: 90, align: 'center', render: (_, r) => r.score ? <Tag color={r.score >= 60 ? 'green' : 'red'}>{r.score >= 60 ? '通过' : '挂科'}</Tag> : '-' }
  ]

  return (
    <div className="page-container">
      <Card title="成绩查询">
        <Space style={{ marginBottom: 16 }}>
          <Text>选择课程：</Text>
          <Select style={{ width: 300 }} placeholder="请选择课程" value={courseId} onChange={load}
            options={courses.map(c => ({ label: `${c.courseName}（${c.courseNo}）`, value: c.courseId }))} />
          <Button icon={<DownloadOutlined />} disabled={!courseId} onClick={handleExport}>导出成绩报表</Button>
        </Space>
        {stat && (
          <Row gutter={16} className="mb-16">
            <Col span={4}><Card size="small"><Statistic title="总人数" value={stat.total} /></Card></Col>
            <Col span={4}><Card size="small"><Statistic title="平均分" value={stat.avgScore} valueStyle={{ color: '#1677ff' }} /></Card></Col>
            <Col span={4}><Card size="small"><Statistic title="最高分" value={stat.maxScore} valueStyle={{ color: '#52c41a' }} /></Card></Col>
            <Col span={4}><Card size="small"><Statistic title="最低分" value={stat.minScore} valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
            <Col span={4}><Card size="small"><Statistic title="及格率" value={stat.passRate} suffix="%" valueStyle={{ color: '#52c41a' }} /></Card></Col>
            <Col span={4}><Card size="small"><Statistic title="挂科率" value={stat.failRate} suffix="%" valueStyle={{ color: '#ff4d4f' }} /></Card></Col>
          </Row>
        )}
        <Table dataSource={data} columns={columns} rowKey="selectionId" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
