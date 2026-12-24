import { useState } from 'react'
import { api } from '../../api.js'
import ConfirmButton from '../../components/ConfirmButton.jsx'
import { useShop } from '../../ShopContext.jsx'

export default function AdminCategoriesPage() {
  const { categories, loadCategories } = useShop()
  const [editing, setEditing] = useState(null)   // the id of the category being changed
  const [error, setError] = useState('')

  // do something, then read the categories again (the header shows them too)
  async function save(path, options) {
    setError('')
    try {
      await api('/admin/categories' + path, options)
      await loadCategories()
      return true
    } catch (e) {
      setError(e.message)
      return false
    }
  }

  return (
    <>
      <title>Categories | Marketplace</title>
      <div className="area-head"><h1>Categories</h1></div>
      {error && <p className="error" role="alert">{error}</p>}

      <section className="panel category-new">
        <h2>Add a category</h2>
        <CategoryForm button="Add category" onSave={(body) => save('', { method: 'POST', body })} />
      </section>

      {categories.length === 0 ? (
        <div className="panel empty"><p>There are no categories yet.</p></div>
      ) : (
        <ul className="panel rows">
          {categories.map((category) => (
            <li key={category.id}>
              {editing === category.id ? (
                <CategoryForm
                  category={category}
                  button="Save"
                  onCancel={() => setEditing(null)}
                  onSave={async (body) => {
                    if (await save('/' + category.id, { method: 'PUT', body })) setEditing(null)
                  }}
                />
              ) : (
                <>
                  <div className="row-main">
                    <b>{category.name}</b>
                    {category.description && <span className="muted">{category.description}</span>}
                  </div>
                  <div className="row-actions">
                    <button type="button" className="link-button" onClick={() => setEditing(category.id)}>Edit<span className="visually-hidden"> {category.name}</span></button>
                    <ConfirmButton label="Delete" confirmLabel={`Yes, delete ${category.name}`} onConfirm={() => save('/' + category.id, { method: 'DELETE' })} />
                  </div>
                </>
              )}
            </li>
          ))}
        </ul>
      )}
    </>
  )
}

function CategoryForm({ category, button, onSave, onCancel }) {
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    setSaving(true)
    const saved = await onSave({ name: data.get('name').trim(), description: data.get('description').trim() || null })
    setSaving(false)
    if (saved && !category) form.reset()
  }

  // the limits are the same as in CategoryRequest
  return (
    <form className="form category-form" onSubmit={handleSubmit}>
      <label>Name<input name="name" defaultValue={category?.name} maxLength={100} required /></label>
      <label>Description (optional)<input name="description" defaultValue={category?.description ?? ''} maxLength={255} /></label>
      <button className="button" disabled={saving}>{button}</button>
      {onCancel && <button type="button" className="button button-light" onClick={onCancel}>Go back</button>}
    </form>
  )
}
