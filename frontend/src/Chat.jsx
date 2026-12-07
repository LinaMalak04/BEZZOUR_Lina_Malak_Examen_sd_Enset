import { useState } from 'react'
import { api } from './api.js'

export default function Chat() {
  const [messages, setMessages] = useState([])
  const [query, setQuery] = useState('')
  const [loading, setLoading] = useState(false)

  const send = async (e) => {
    e.preventDefault()
    if (!query.trim()) return
    const question = query
    setMessages(m => [...m, { from: 'user', text: question }])
    setQuery('')
    setLoading(true)
    try {
      const answer = await api.chat(question)
      setMessages(m => [...m, { from: 'bot', text: answer }])
    } catch (err) {
      setMessages(m => [...m, { from: 'bot', text: 'Erreur : ' + err.message }])
    }
    setLoading(false)
  }

  return (
    <section>
      <h2>Assistant bancaire</h2>
      <div className="chat">
        {messages.map((m, i) => <div key={i} className={'bubble ' + m.from}>{m.text}</div>)}
        {loading && <div className="bubble bot">...</div>}
      </div>
      <form onSubmit={send}>
        <input className="grow" placeholder="Posez une question sur vos bénéficiaires ou vos virements" value={query} onChange={e => setQuery(e.target.value)} />
        <button type="submit" disabled={loading}>Envoyer</button>
      </form>
    </section>
  )
}
