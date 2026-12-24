import { useState } from 'react'
import { api } from '../../api.js'
import ConfirmButton from '../../components/ConfirmButton.jsx'
import LoadError from '../../components/LoadError.jsx'
import { count, formatDate } from '../../format.js'
import { useApi } from '../../useApi.js'

const ROLE = { BUYER: 'Buyer', SELLER: 'Seller', ADMIN: 'Admin' }

export default function AdminUsersPage() {
  const { data: users, error, setData } = useApi('/admin/users')
  const [search, setSearch] = useState('')
  const [saving, setSaving] = useState(false)
  const [actionError, setActionError] = useState('')

  // action: approve-seller, reject-seller, block or unblock
  async function change(user, action) {
    setSaving(true)
    setActionError('')
    try {
      const changed = await api(`/admin/users/${user.id}/${action}`, { method: 'PUT' })
      // approve and reject send back fewer fields, so we keep the old ones too
      setData((old) => old.map((u) => (u.id === user.id ? { ...u, ...changed } : u)))
    } catch (e) {
      setActionError(e.message)
    } finally {
      setSaving(false)
    }
  }

  if (error) return <LoadError error={error} />
  if (!users) return null

  const requests = users.filter((user) => user.sellerRequested)
  const text = search.trim().toLowerCase()
  const found = users.filter((user) => (user.fullName + ' ' + user.email).toLowerCase().includes(text))

  return (
    <>
      <title>Users | Marketplace</title>
      <div className="area-head"><h1>Users</h1></div>
      {actionError && <p className="error" role="alert">{actionError}</p>}

      {requests.length > 0 && (
        <section className="todo">
          <h2>{count(requests.length, 'person wants', 'people want')} to sell</h2>
          <ul>
            {requests.map((user) => (
              <li key={user.id}>
                <span><b>{user.fullName}</b><br />{user.email}</span>
                <span className="todo-buttons">
                  <button type="button" className="button" disabled={saving} onClick={() => change(user, 'approve-seller')}>Approve<span className="visually-hidden"> {user.fullName}</span></button>
                  <button type="button" className="button button-light" disabled={saving} onClick={() => change(user, 'reject-seller')}>Reject<span className="visually-hidden"> {user.fullName}</span></button>
                </span>
              </li>
            ))}
          </ul>
        </section>
      )}

      <input type="search" className="filter-input" placeholder="Find by name or email" aria-label="Find a user" value={search} onChange={(e) => setSearch(e.target.value)} />
      {found.length === 0 && <div className="panel empty"><p>Nobody matches “{search}”.</p></div>}
      {found.length > 0 && (
        <ul className="panel rows">
          {found.map((user) => (
            <li key={user.id}>
              <div className="row-main">
                <b>{user.fullName}</b>
                <span className="muted">{user.email}</span>
              </div>
              <div className="row-side">
                <b>{ROLE[user.role]}</b>
                <span className="muted">{user.enabled ? `Since ${formatDate(user.createdAt)}` : 'Blocked'}</span>
              </div>
              <div className="row-actions">
                {user.role !== 'ADMIN' && (user.enabled
                  ? <ConfirmButton label="Block" confirmLabel={`Yes, block ${user.fullName}`} disabled={saving} onConfirm={() => change(user, 'block')} />
                  : <button type="button" className="link-button" disabled={saving} onClick={() => change(user, 'unblock')}>Unblock</button>)}
              </div>
            </li>
          ))}
        </ul>
      )}
    </>
  )
}
