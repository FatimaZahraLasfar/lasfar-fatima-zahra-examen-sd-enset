import { useEffect, useState } from 'react'
import { beneficiariesApi, afterWrite } from '../api.js'

const EMPTY = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' }

export default function Beneficiaries() {
  const [items, setItems] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [editingId, setEditingId] = useState(null)
  const [keyword, setKeyword] = useState('')
  const [error, setError] = useState('')
  const [info, setInfo] = useState('')

  const load = async (kw = keyword) => {
    try { setItems(await beneficiariesApi.list(kw)) }
    catch (e) { setError(e.message) }
  }

  useEffect(() => { load('') }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError(''); setInfo('')
    try {
      if (editingId) {
        await beneficiariesApi.update(editingId, form)
        setInfo('Bénéficiaire modifié')
      } else {
        await beneficiariesApi.create(form)
        setInfo('Bénéficiaire créé')
      }
      setForm(EMPTY); setEditingId(null)
      await afterWrite(() => load())
    } catch (err) { setError(err.message) }
  }

  const edit = (b) => {
    setEditingId(b.id)
    setForm({ nom: b.nom, prenom: b.prenom, rib: b.rib, type: b.type })
    setError(''); setInfo('')
  }

  const remove = async (id) => {
    if (!window.confirm('Supprimer ce bénéficiaire ?')) return
    setError(''); setInfo('')
    try {
      await beneficiariesApi.remove(id)
      setInfo('Bénéficiaire supprimé')
      await afterWrite(() => load())
    } catch (err) { setError(err.message) }
  }

  return (
    <section>
      <h2>Bénéficiaires</h2>
      {error && <div className="alert error">{error}</div>}
      {info && <div className="alert success">{info}</div>}

      <form className="card form" onSubmit={submit}>
        <h3>{editingId ? 'Modifier le bénéficiaire' : 'Ajouter un bénéficiaire'}</h3>
        <div className="grid">
          <label>Nom<input name="nom" value={form.nom} onChange={change} required /></label>
          <label>Prénom<input name="prenom" value={form.prenom} onChange={change} required /></label>
          <label>RIB (24 chiffres)
            <input name="rib" value={form.rib} onChange={change} maxLength={24} required />
          </label>
          <label>Type de personne
            <select name="type" value={form.type} onChange={change}>
              <option value="PHYSIQUE">Physique</option>
              <option value="MORALE">Morale</option>
            </select>
          </label>
        </div>
        <div className="actions">
          <button type="submit" className="primary">{editingId ? 'Enregistrer' : 'Ajouter'}</button>
          {editingId && (
            <button type="button" onClick={() => { setEditingId(null); setForm(EMPTY) }}>Annuler</button>
          )}
        </div>
      </form>

      <div className="toolbar">
        <input placeholder="Rechercher (nom, prénom, RIB)…" value={keyword}
               onChange={(e) => setKeyword(e.target.value)} />
        <button onClick={() => load()}>Rechercher</button>
      </div>

      <table>
        <thead>
          <tr><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {items.length === 0 && <tr><td colSpan={5} className="empty">Aucun bénéficiaire</td></tr>}
          {items.map((b) => (
            <tr key={b.id}>
              <td>{b.nom}</td><td>{b.prenom}</td><td className="mono">{b.rib}</td><td>{b.type}</td>
              <td className="row-actions">
                <button onClick={() => edit(b)}>Modifier</button>
                <button className="danger" onClick={() => remove(b.id)}>Supprimer</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
