import React, { useEffect, useState } from 'react'
import { Card, Table, Row, Col, Statistic, Tag, Button, message } from 'antd'
import { DownloadOutlined } from '@ant-design/icons'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

export default function StudentScores() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const bizId = getBizId()

  const loadData = async () => {
    setLoading(true)
    try {
      const res = await request.get(`/scores/student/${bizId}`)
      setData(res.data || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData() }, [])

  const finished = data.filter(d => d.status === 'FINISHED' && d.score !== null)
  const totalCredit = finished.reduce((sum, s) => sum + (s.credit || 0) * (s.score >= 60 ? 1 : 0), 0)
  const avgScore = finished.length > 0 ? (finished.reduce((sum, s) => sum + Number(s.score), 0) / finished.length).toFixed(1) : 0
  // GPA 简易换算
  const gpa = finished.length > 0 ? (finished.reduce((sum, s) => sum + scoreToGpa(s.score), 0) / finished.length).toFixed(2) : 0

  function scoreToGpa(score) {
    if (score >= 90) return 4.0
    if (score >= 80) return 3.0
    if (score >= 70) return 2.0
    if (score >= 60) return 1.0
    return 0
  }

  const handleExport = () => {
    const rows = [['课程编号', '课程名称', '学分', '成绩', '状态']]
    finished.forEach(r => rows.push([r.courseNo, r.courseName, r.credit, r.score, r.status === 'FINISHED' ? '已结课' : '']))
    const csv = '\uFEFF' + rows.map(r => r.join(',')).join('\n')
    const blob = new Blob([csv], { type: 'text/csv' })
    const link = document.createElement('a')
    link.href = URL.createObjectURL(blob)
    link.download = '我的成绩单.csv'
    link.click()
    message.success('导出成功')
  }

  const columns = [
    { title: '课程编号', dataIndex: 'courseNo', width: 100 },
    { title: '课程名称', dataIndex: 'courseName' },
    { title: '学分', dataIndex: 'credit', width: 70, align: 'center' },
    { title: '任课教师', dataIndex: 'teacherName', width: 100 },
    { title: '学期', dataIndex: 'semester', width: 130 },
    {
      title: '成绩', width: 80, align: 'center',
      render: (_, r) => r.score ? <span style={{ color: r.score >= 60 ? '#52c41a' : '#ff4d4f', fontWeight: 600 }}>{r.score}</span> : '-'
    },
    {
      title: '结果', width: 90, align: 'center',
      render: (_, r) => r.score ? <Tag color={r.score >= 60 ? 'green' : 'red'}>{r.score >= 60 ? '通过' : '挂科'}</Tag> : '-'
    }
  ]

  return (
    <div className="page-container">
      <Row gutter={16} className="mb-16">
        <Col span={8}><Card><Statistic title="已修课程" value={finished.length} suffix="门" /></Card></Col>
        <Col span={8}><Card><Statistic title="已获学分" value={totalCredit} suffix="分" valueStyle={{ color: '#faad14' }} /></Card></Col>
        <Col span={8}><Card><Statistic title="平均分 / GPA" value={avgScore} suffix={`/ ${gpa}`} valueStyle={{ color: '#1677ff' }} /></Card></Col>
      </Row>
      <Card title="我的成绩单" extra={<Button icon={<DownloadOutlined />} onClick={handleExport}>导出成绩单</Button>}>
        <Table dataSource={finished} columns={columns} rowKey="selectionId" loading={loading} pagination={false} />
      </Card>
    </div>
  )
}
