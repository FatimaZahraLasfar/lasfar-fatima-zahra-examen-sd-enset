import { useEffect, useState } from 'react'
import { beneficiariesApi, transfersApi, afterWrite } from '../api.js'

const EMPTY = { beneficiaryId: '', sourceRib: '', amount: '', description: '', type: 'NORMAL' }
const STATUSES = ['PENDING', 'EXECUTED', 'REJECTED', 'CANCELED']

export default function Transfers() {
  const [transfers, setTransfers] = useState([])
  const [beneficiaries, setBeneficiaries] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [filter, setFilter] = useState('')
  const [error, setError] = useState('')
  const [info, setInfo] = useState('')

  const nameOf = (id) => {
    const b = beneficiaries.find((x) => x.id === id)
    return b ? `${b.prenom} ${b.nom}` : id
  }

  const load = async (status = filter) => {
    try { setTransfers(await transfersApi.list({ status })) }
    catch (e) { setError(e.message) }
  }

  useEffect(() => {
    beneficiariesApi.list().then(setBeneficiaries).catch((e) => setError(e.message))
    load('')
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError(''); setInfo('')
    try {
      await transfersApi.create({ ...form, amount: Number(form.amount) })
      setInfo('Virement créé (état PENDING)')
      setForm(EMPTY)
      await afterWrite(() => load())
    } catch (err) { setError(err.message) }
  }

  const act = async (fn, msg) => {
    setError(''); setInfo('')
    try {
      await fn()
      setInfo(msg)
      await afterWrite(() => load())
    } catch (err) { setError(err.message) }
  }

  const reject = (id) => {
    const reason = window.prompt('Motif du rejet ?') ?? ''
    act(() => transfersApi.reject(id, reason), 'Virement rejeté')
  }

  const onFilter = (e) => { setFilter(e.target.value); load(e.target.value) }

  return (
    <section>
      <h2>Virements</h2>
      {error && <div className="alert error">{error}</div>}
      {info && <div className="alert success">{info}</div>}

      <form className="card form" onSubmit={submit}>
        <h3>Nouveau virement</h3>
        <div className="grid">
          <label>Bénéficiaire
            <select name="beneficiaryId" value={form.beneficiaryId} onChange={change} required>
              <option value="">— choisir —</option>
              {beneficiaries.map((b) => (
                <option key={b.id} value={b.id}>{b.prenom} {b.nom}</option>
              ))}
            </select>
          </label>
          <label>RIB du compte débité
            <input name="sourceRib" value={form.sourceRib} onChange={change} required />
          </label>
          <label>Montant (DH)
            <input name="amount" type="number" step="0.01" value={form.amount} onChange={change} required />
          </label>
          <label>Type
            <select name="type" value={form.type} onChange={change}>
              <option value="NORMAL">Normal</option>
              <option value="INSTANTANE">Instantané</option>
            </select>
          </label>
          <label className="wide">Description
            <input name="description" value={form.description} onChange={change} />
          </label>
        </div>
        <div className="actions"><button type="submit" className="primary">Créer le virement</button></div>
      </form>

      <div className="toolbar">
        <label>Filtrer par état&nbsp;
          <select value={filter} onChange={onFilter}>
            <option value="">Tous</option>
            {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
        </label>
        <button onClick={() => load()}>Actualiser</button>
      </div>

      <table>
        <thead>
          <tr><th>Date</th><th>Bénéficiaire</th><th>Compte débité</th><th>Montant</th>
              <th>Type</th><th>État</th><th>Description</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {transfers.length === 0 && <tr><td colSpan={8} className="empty">Aucun virement</td></tr>}
          {transfers.map((t) => (
            <tr key={t.id}>
              <td>{new Date(t.date).toLocaleString('fr-FR')}</td>
              <td>{nameOf(t.beneficiaryId)}</td>
              <td className="mono">{t.sourceRib}</td>
              <td>{Number(t.amount).toLocaleString('fr-FR')} DH</td>
              <td>{t.type}</td>
              <td><span className={`badge ${t.status}`}>{t.status}</span>
                  {t.rejectionReason && <div className="small">{t.rejectionReason}</div>}</td>
              <td>{t.description}</td>
              <td className="row-actions">
                {t.status === 'PENDING' && (
                  <>
                    <button className="primary" onClick={() => act(() => transfersApi.execute(t.id), 'Virement exécuté')}>Exécuter</button>
                    <button onClick={() => reject(t.id)}>Rejeter</button>
                    {t.type === 'NORMAL' && (
                      <button className="danger" onClick={() => act(() => transfersApi.cancel(t.id), 'Virement annulé')}>Annuler</button>
                    )}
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
