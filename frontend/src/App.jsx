import React, { useState } from 'react'

async function api(path, method='GET', body=null, token=null, headers={}) {
  const h = { 'Content-Type': 'application/json', ...headers }
  if (token) h['Authorization'] = `Bearer ${token}`
  const res = await fetch(path, { method, headers: h, body: body ? JSON.stringify(body) : null })
  if (!res.ok) {
    const err = await res.json().catch(()=>({error: res.statusText}))
    throw new Error(err.error || `HTTP ${res.status}`)
  }
  return res.json()
}

export default function App() {
  const [username, setUsername] = useState('alexandre')
  const [token, setToken] = useState('')
  const [acc1, setAcc1] = useState(null)
  const [acc2, setAcc2] = useState(null)
  const [amount, setAmount] = useState(100)
  const [log, setLog] = useState([])

  const addLog = (m) => setLog(l => [`${new Date().toLocaleTimeString()} ${m}`, ...l])

  const getToken = async () => {
    const data = await api('/auth/token', 'POST', { username })
    setToken(data.token)
    addLog('Token obtido')
  }

  const createAccounts = async () => {
    const a1 = await api('/api/accounts', 'POST', { ownerName: 'Alice', currency:'BRL', initialBalance: 1000 }, token)
    const a2 = await api('/api/accounts', 'POST', { ownerName: 'Bob', currency:'BRL', initialBalance: 0 }, token)
    setAcc1(a1); setAcc2(a2)
    addLog('Contas criadas')
  }

  const transfer = async () => {
    const idem = crypto.randomUUID()
    const t = await api('/api/transfers', 'POST', {
      debitAccountId: acc1.id, creditAccountId: acc2.id, amount: Number(amount), currency: 'BRL'
    }, token, {'Idempotency-Key': idem})
    addLog(`Transferência ${t.id} status=${t.status}`)
  }

  return (
    <div style={{fontFamily:'Inter, system-ui, Arial', margin:'2rem auto', maxWidth:900}}>
      <h1>FinLedger Dashboard</h1>
      <p>Fluxo demo: gerar token → criar contas → transferir com idempotência.</p>

      <div style={{display:'grid', gridTemplateColumns:'1fr 1fr', gap:'1rem'}}>
        <div style={{padding:'1rem', border:'1px solid #ddd', borderRadius:12}}>
          <h2>1) Autenticação (JWT)</h2>
          <input value={username} onChange={e=>setUsername(e.target.value)} placeholder="username" />
          <button onClick={getToken} disabled={!username}>Gerar token</button>
          <p style={{wordBreak:'break-all'}}>{token ? `Bearer ${token.slice(0,50)}...` : ''}</p>
        </div>

        <div style={{padding:'1rem', border:'1px solid #ddd', borderRadius:12}}>
          <h2>2) Contas</h2>
          <button onClick={createAccounts} disabled={!token}>Criar Alice & Bob</button>
          <pre>{acc1 ? JSON.stringify({acc1, acc2}, null, 2) : 'Sem contas ainda'}</pre>
        </div>

        <div style={{padding:'1rem', border:'1px solid #ddd', borderRadius:12}}>
          <h2>3) Transferência</h2>
          <label>Valor (BRL): </label>
          <input type="number" value={amount} onChange={e=>setAmount(e.target.value)} />
          <div>
            <button onClick={transfer} disabled={!token || !acc1 || !acc2}>Transferir</button>
          </div>
        </div>

        <div style={{padding:'1rem', border:'1px solid #ddd', borderRadius:12}}>
          <h2>Logs</h2>
          <ul>
            {log.map((l,i)=>(<li key={i}>{l}</li>))}
          </ul>
        </div>
      </div>
    </div>
  )
}
