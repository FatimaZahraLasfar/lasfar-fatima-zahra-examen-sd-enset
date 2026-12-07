import { useState } from 'react'
import Beneficiaries from './components/Beneficiaries.jsx'
import Transfers from './components/Transfers.jsx'
import ChatBot from './components/ChatBot.jsx'

const TABS = [
  { id: 'beneficiaries', label: 'Bénéficiaires' },
  { id: 'transfers', label: 'Virements' },
  { id: 'chat', label: 'Assistant' },
]

export default function App() {
  const [tab, setTab] = useState('beneficiaries')

  return (
    <div className="app">
      <header>
        <h1>🏦 Banque – Espace client</h1>
        <nav>
          {TABS.map((t) => (
            <button key={t.id} className={tab === t.id ? 'tab active' : 'tab'} onClick={() => setTab(t.id)}>
              {t.label}
            </button>
          ))}
        </nav>
      </header>
      <main>
        {tab === 'beneficiaries' && <Beneficiaries />}
        {tab === 'transfers' && <Transfers />}
        {tab === 'chat' && <ChatBot />}
      </main>
    </div>
  )
}
