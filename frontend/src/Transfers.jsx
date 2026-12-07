import { useEffect, useState } from 'react'
import { api } from './api.js'

const empty = { beneficiaryId: '', sourceRib: '', amount: '', description: '', type: 'NORMAL' }

export default function Transfers() {
  const [transfers, setTransfers] = useState([])
  const [beneficiaries, setBeneficiaries] = useState([])
  const [form, setForm] = useState(empty)
  const [message, setMessage] = useState(null)

  const load = () => {
    api.getTransfers().then(setTransfers).catch(e => setMessage({ error: true, text: e.message }))
    api.getBeneficiaries().then(setBeneficiaries).catch(() => {})
  }
  useEffect(() => { load() }, [])

  const nameOf = (id) => {
    const b = beneficiaries.find(x => x.id === id)
    return b ? `${b.nom} ${b.prenom ?? ''}` : id
  }

  const submit = async (e) => {
    e.preventDefault()
    try {
      await api.createTransfer({ ...form, amount: Number(form.amount) })
      setMessage({ error: false, text: 'Virement créé (état PENDING)' })
      setForm(empty)
      setTimeout(load, 500)
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  const changeStatus = async (id, status) => {
    try {
      await api.changeStatus(id, status)
      setMessage({ error: false, text: `Virement passé à ${status}` })
      setTimeout(load, 500)
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  return (
    <section>
      <h2>Nouveau virement</h2>
      <form onSubmit={submit}>
        <select value={form.beneficiaryId} onChange={e => setForm({ ...form, beneficiaryId: e.target.value })}>
          <option value="">-- Bénéficiaire --</option>
          {beneficiaries.map(b => <option key={b.id} value={b.id}>{b.nom} {b.prenom}</option>)}
        </select>
        <input placeholder="RIB du compte débité" value={form.sourceRib} onChange={e => setForm({ ...form, sourceRib: e.target.value })} />
        <input placeholder="Montant (DH)" type="number" value={form.amount} onChange={e => setForm({ ...form, amount: e.target.value })} />
        <input placeholder="Description" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
        <select value={form.type} onChange={e => setForm({ ...form, type: e.target.value })}>
          <option value="NORMAL">Normal</option>
          <option value="INSTANTANE">Instantané</option>
        </select>
        <button type="submit">Envoyer</button>
      </form>
      {message && <p className={message.error ? 'error' : 'success'}>{message.text}</p>}

      <h2>Mes virements ({transfers.length})</h2>
      <table>
        <thead><tr><th>Date</th><th>Bénéficiaire</th><th>Montant</th><th>Description</th><th>Type</th><th>État</th><th>Actions</th></tr></thead>
        <tbody>
          {transfers.map(t => (
            <tr key={t.id}>
              <td>{t.date?.substring(0, 16).replace('T', ' ')}</td>
              <td>{nameOf(t.beneficiaryId)}</td>
              <td>{t.amount} DH</td>
              <td>{t.description}</td>
              <td>{t.type}</td>
              <td><span className={'status ' + t.status}>{t.status}</span></td>
              <td>
                {t.status === 'PENDING' && (
                  <>
                    <button className="small" onClick={() => changeStatus(t.id, 'EXECUTED')}>Exécuter</button>
                    <button className="small" onClick={() => changeStatus(t.id, 'REJECTED')}>Rejeter</button>
                    <button className="small" onClick={() => changeStatus(t.id, 'CANCELED')}>Annuler</button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
