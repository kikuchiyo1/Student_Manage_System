import React, { useEffect, useState } from 'react'
import { Card, Table, Button, Input, Space, Tag, Modal, message, Typography } from 'antd'
import { SearchOutlined, StarOutlined } from '@ant-design/icons'
import request from '../../utils/request'
import { getBizId } from '../../utils/auth'

const { Text } = Typography

export default function StudentCourses() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const [keyword, setKeyword] = useState('')
  const [evalVisible, setEvalVisible] = useState(false)
  const [evalData, setEvalData] = useState(null)
  const bizId = getBizId()

  const loadData = async (kw = keyword) => {
    setLoading(true)
    try {
      const res = await request.get('/courses/page', { params: { size: 100, keyword: kw, status: 'OPEN' } })
      setData(res.data.records || [])
    } catch (e) {} finally { setLoading(false) }
  }

  useEffect(() => { loadData('') }, [])

  // 选课：先 AI 预警，再选课
  const handleSelect = async (course) => {
    try {
      const warnRes = await request.get('/ai/student/warning', { params: { studentId: bizId, courseId: course.courseId } })
      const warn = warnRes.data
      if (warn.hasRisk && warn.riskLevel === 'HIGH') {
        // 高风险直接阻止
        Modal.error({ title: 'AI 选课风险预警（高风险）', content: warn.warnings.join('\n') })
        return
      }
      if (warn.hasRisk) {
        // 中低风险确认
        const confirmed = await new Promise(resolve => {
          Modal.confirm({
            title: 'AI 选课风险预警',
            content: warn.warnings.join('\n') + '\n\n是否仍要继续选课？',
            okText: '继续选课',
            cancelText: '取消',
            onOk: () => resolve(true),
            onCancel: () => resolve(false)
          })
        })
        if (!confirmed) return
      }
      // 执行选课
      await request.post('/selections/select', { studentId: bizId, courseId: course.courseId })
      message.success('选课成功！')
      loadData()
    } catch (e) {}
  }

  // AI 课程测评
  const handleEvaluate = async (courseId) => {
    try {
      const res = await request.get(`/ai/student/evaluate/${courseId}`)
      setEvalData(res.data)
      setEvalVisible(true)
    } catch (e) {}
  }

  const columns = [
    { title: '课程编号', dataIndex: 'courseNo', width: 100 },
    { title: '课程名称', dataIndex: 'courseName' },
    { title: '学分', dataIndex: 'credit', width: 70, align: 'center' },
    { title: '任课教师', dataIndex: 'teacherName', width: 100 },
    { title: '上课时间', dataIndex: 'courseTime', width: 120 },
    { title: '难度', dataIndex: 'difficulty', width: 70, align: 'center', render: v => <Text>{v}/5</Text> },
    {
      title: '选课容量', width: 120, align: 'center',
      render: (_, r) => <Text>{r.selectedCount}/{r.capacity}</Text>
    },
    {
      title: '操作', width: 200, align: 'center', fixed: 'right',
      render: (_, r) => (
        <Space>
          <Button type="primary" size="small" onClick={() => handleSelect(r)}>选课</Button>
          <Button size="small" icon={<StarOutlined />} onClick={() => handleEvaluate(r.courseId)}>AI测评</Button>
        </Space>
      )
    }
  ]

  return (
    <div className="page-container">
      <Card title="课程浏览" extra={
        <Space>
          <Input placeholder="搜索课程编号/名称" value={keyword} onChange={e => setKeyword(e.target.value)} onPressEnter={() => loadData()} allowClear />
          <Button type="primary" icon={<SearchOutlined />} onClick={() => loadData()}>搜索</Button>
        </Space>
      }>
        <Table dataSource={data} columns={columns} rowKey="courseId" loading={loading}
          scroll={{ x: 900 }} pagination={{ pageSize: 10 }} />
      </Card>

      <Modal title="AI 课程测评报告" open={evalVisible} onCancel={() => setEvalVisible(false)}
        footer={null} width={640}>
        {evalData && (
          <div>
            <Space style={{ marginBottom: 16 }}>
              <Tag color="orange">难度指数 {evalData.difficultyIndex}/5</Tag>
              <Tag color="green">性价比 {evalData.costPerformance}/5</Tag>
              <Tag color="purple">推荐指数 {evalData.recommendIndex}/5</Tag>
            </Space>
            <div style={{ fontSize: 24, color: '#faad14' }}>{evalData.recommendStars}</div>
            <div className="ai-report" style={{ marginTop: 16 }}>{evalData.report}</div>
          </div>
        )}
      </Modal>
    </div>
  )
}
