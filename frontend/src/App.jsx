import { useState } from 'react'
import Beneficiaries from './Beneficiaries.jsx'
import Transfers from './Transfers.jsx'
import Chat from './Chat.jsx'

export default function App() {
  const [page, setPage] = useState('beneficiaries')

  return (
    <div>
      <header>
        <h1>E-Bank</h1>
        <nav>
          <button className={page === 'beneficiaries' ? 'active' : ''} onClick={() => setPage('beneficiaries')}>Bénéficiaires</button>
          <button className={page === 'transfers' ? 'active' : ''} onClick={() => setPage('transfers')}>Virements</button>
          <button className={page === 'chat' ? 'active' : ''} onClick={() => setPage('chat')}>Assistant</button>
        </nav>
      </header>
      <main>
        {page === 'beneficiaries' && <Beneficiaries />}
        {page === 'transfers' && <Transfers />}
        {page === 'chat' && <Chat />}
      </main>
    </div>
  )
}
