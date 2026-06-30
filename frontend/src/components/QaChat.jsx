import React, { useState, useRef, useEffect } from 'react'
import { FloatButton, Drawer, Input, Button, List, Typography, Space, Tag } from 'antd'
import { RobotOutlined, SendOutlined, UserOutlined } from '@ant-design/icons'
import request from '../utils/request'

const { Text, Paragraph } = Typography

// 智能问答助手：悬浮按钮 + 抽屉聊天窗
export default function QaChat({ role }) {
  const [open, setOpen] = useState(false)
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [messages, setMessages] = useState([
    { role: 'bot', text: '您好！我是 AI 选课问答助手，可为您解答选课规则、学分计算、成绩录入、数据运维等问题。请问有什么可以帮您？', suggestions: [] }
  ])
  const listRef = useRef(null)

  useEffect(() => {
    if (listRef.current) {
      listRef.current.scrollTop = listRef.current.scrollHeight
    }
  }, [messages])

  const ask = async (question) => {
    if (!question || !question.trim()) return
    const newMessages = [...messages, { role: 'user', text: question }]
    setMessages(newMessages)
    setInput('')
    setLoading(true)
    try {
      const res = await request.post('/qa/ask', { role, question })
      setMessages([...newMessages, { role: 'bot', text: res.data.answer, suggestions: res.data.suggestions || [] }])
    } catch (e) {
      setMessages([...newMessages, { role: 'bot', text: '抱歉，服务暂时不可用，请稍后再试。', suggestions: [] }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <>
      <FloatButton
        icon={<RobotOutlined />}
        type="primary"
        tooltip="AI 智能问答助手"
        onClick={() => setOpen(true)}
        style={{ right: 32, bottom: 32, width: 48, height: 48 }}
      />
      <Drawer
        title={<Space><RobotOutlined style={{ color: '#1677ff' }} /> AI 智能问答助手</Space>}
        placement="right"
        open={open}
        onClose={() => setOpen(false)}
        width={420}
        styles={{ body: { padding: 0, display: 'flex', flexDirection: 'column' } }}
      >
        <div ref={listRef} style={{ flex: 1, overflow: 'auto', padding: 16, background: '#f5f5f5' }}>
          {messages.map((msg, i) => (
            <div key={i} style={{
              display: 'flex',
              flexDirection: msg.role === 'user' ? 'row-reverse' : 'row',
              marginBottom: 12
            }}>
              <div style={{
                maxWidth: '80%',
                background: msg.role === 'user' ? '#1677ff' : '#fff',
                color: msg.role === 'user' ? '#fff' : '#333',
                padding: '8px 12px',
                borderRadius: 8,
                boxShadow: '0 1px 2px rgba(0,0,0,0.1)',
                whiteSpace: 'pre-wrap'
              }}>
                {msg.text}
              </div>
            </div>
          ))}
          {/* 推荐问题 */}
          {messages.length > 0 && messages[messages.length - 1].suggestions && messages[messages.length - 1].suggestions.length > 0 && (
            <div style={{ marginTop: 8 }}>
              <Text type="secondary" style={{ fontSize: 12 }}>💡 您还可以问：</Text>
              <div style={{ marginTop: 4 }}>
                {messages[messages.length - 1].suggestions.map((s, i) => (
                  <Tag
                    key={i}
                    style={{ marginBottom: 4, cursor: 'pointer' }}
                    color="blue"
                    onClick={() => ask(s)}
                  >
                    {s}
                  </Tag>
                ))}
              </div>
            </div>
          )}
        </div>
        <div style={{ padding: 12, borderTop: '1px solid #f0f0f0', background: '#fff' }}>
          <Space.Compact style={{ width: '100%' }}>
            <Input
              placeholder="输入您的问题..."
              value={input}
              onChange={e => setInput(e.target.value)}
              onPressEnter={() => ask(input)}
              disabled={loading}
            />
            <Button type="primary" icon={<SendOutlined />} loading={loading} onClick={() => ask(input)} />
          </Space.Compact>
        </div>
      </Drawer>
    </>
  )
}
