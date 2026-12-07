import { useEffect, useState } from 'react'
import { api } from './api.js'

const empty = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' }

export default function Beneficiaries() {
  const [list, setList] = useState([])
  const [form, setForm] = useState(empty)
  const [message, setMessage] = useState(null)

  const load = () => api.getBeneficiaries().then(setList).catch(e => setMessage({ error: true, text: e.message }))
  useEffect(() => { load() }, [])

  const submit = async (e) => {
    e.preventDefault()
    try {
      await api.createBeneficiary(form)
      setMessage({ error: false, text: 'Bénéficiaire créé' })
      setForm(empty)
      setTimeout(load, 500) // laisse le temps a la projection (cote lecture) de se mettre a jour
    } catch (err) {
      setMessage({ error: true, text: err.message })
    }
  }

  return (
    <section>
      <h2>Nouveau bénéficiaire</h2>
      <form onSubmit={submit}>
        <input placeholder="Nom" value={form.nom} onChange={e => setForm({ ...form, nom: e.target.value })} />
        <input placeholder="Prénom" value={form.prenom} onChange={e => setForm({ ...form, prenom: e.target.value })} />
        <input placeholder="RIB (24 chiffres)" value={form.rib} onChange={e => setForm({ ...form, rib: e.target.value })} />
        <select value={form.type} onChange={e => setForm({ ...form, type: e.target.value })}>
          <option value="PHYSIQUE">Personne physique</option>
          <option value="MORALE">Personne morale</option>
        </select>
        <button type="submit">Ajouter</button>
      </form>
      {message && <p className={message.error ? 'error' : 'success'}>{message.text}</p>}

      <h2>Mes bénéficiaires ({list.length})</h2>
      <table>
        <thead><tr><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th></tr></thead>
        <tbody>
          {list.map(b => (
            <tr key={b.id}><td>{b.nom}</td><td>{b.prenom}</td><td>{b.rib}</td><td>{b.type}</td></tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
