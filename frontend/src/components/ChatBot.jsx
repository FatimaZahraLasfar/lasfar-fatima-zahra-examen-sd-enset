import { useEffect, useRef, useState } from 'react'
import { chatApi } from '../api.js'

const conversationId = 'conv-' + Math.random().toString(36).slice(2, 10)

export default function ChatBot() {
  const [messages, setMessages] = useState([
    { role: 'bot', text: 'Bonjour ! Je peux vous renseigner sur vos bénéficiaires et vos virements.' },
  ])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const endRef = useRef(null)

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: 'smooth' }) }, [messages])

  const send = async (e) => {
    e.preventDefault()
    const text = input.trim()
    if (!text || loading) return
    setMessages((m) => [...m, { role: 'user', text }])
    setInput('')
    setLoading(true)
    try {
      const res = await chatApi.send(conversationId, text)
      setMessages((m) => [...m, { role: 'bot', text: res.answer }])
    } catch (err) {
      setMessages((m) => [...m, { role: 'bot', text: '⚠️ ' + err.message }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <section>
      <h2>Assistant conversationnel</h2>
      <div className="chat card">
        <div className="messages">
          {messages.map((m, i) => (
            <div key={i} className={`bubble ${m.role}`}>{m.text}</div>
          ))}
          {loading && <div className="bubble bot">…</div>}
          <div ref={endRef} />
        </div>
        <form className="chat-input" onSubmit={send}>
          <input value={input} onChange={(e) => setInput(e.target.value)}
                 placeholder="Ex : Montre-moi mes virements en attente" />
          <button type="submit" className="primary" disabled={loading}>Envoyer</button>
        </form>
      </div>
    </section>
  )
}
