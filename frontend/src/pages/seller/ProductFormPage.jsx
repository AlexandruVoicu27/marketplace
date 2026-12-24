import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../../api.js'
import LoadError from '../../components/LoadError.jsx'
import PhotoPicker from '../../components/PhotoPicker.jsx'
import Price from '../../components/Price.jsx'
import ProductImage from '../../components/ProductImage.jsx'
import { uploadPhoto } from '../../photo.js'
import { useShop } from '../../ShopContext.jsx'
import { useApi } from '../../useApi.js'

const EMPTY = { name: '', categoryId: '', price: '', stock: '', imageUrl: '', description: '' }

// /seller/products/new
export function NewProductPage() {
  return <ProductForm title="Add a product" product={EMPTY} />
}

// /seller/products/5/edit
export function EditProductPage() {
  const { id } = useParams()
  const { data, error, loading } = useApi(`/seller/products/${id}`)
  if (error) return <LoadError error={error} />
  if (loading) return null
  return <ProductForm key={id} title="Edit product" product={data} />
}

function ProductForm({ title, product }) {
  const { categories } = useShop()
  const navigate = useNavigate()
  const [form, setForm] = useState({ ...product, imageUrl: product.imageUrl ?? '', description: product.description ?? '' })
  const [photo, setPhoto] = useState(null)   // { blob, preview }: a new photo, not sent to the backend yet
  const [preparing, setPreparing] = useState(false)   // the photo is being made smaller
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  // preview is a temporary address in the browser's memory: free it when the photo changes
  useEffect(() => () => { if (photo) URL.revokeObjectURL(photo.preview) }, [photo])

  // a new photo, a link, or none: only one of them at a time
  function changePhoto(blob, imageUrl = '') {
    setPhoto(blob && { blob, preview: URL.createObjectURL(blob) })
    setForm((old) => ({ ...old, imageUrl }))   // old: the seller may have typed while the photo was being prepared
  }

  // one function for all the fields: the name of the field says what to change
  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSaving(true)
    try {
      let imageUrl = form.imageUrl.trim() || null
      if (photo) {
        imageUrl = await uploadPhoto(photo.blob)
        // if saving the product fails, the next try doesn't send the photo again
        changePhoto(null, imageUrl)
      }
      const body = {
        name: form.name.trim(),
        categoryId: Number(form.categoryId),
        price: Number(form.price),
        stock: Number(form.stock),
        imageUrl,
        description: form.description.trim() || null,
      }
      if (product.id) await api(`/seller/products/${product.id}`, { method: 'PUT', body })
      else await api('/seller/products', { method: 'POST', body })
      navigate('/seller/products', { state: { notice: product.id ? `Saved “${body.name}”.` : `“${body.name}” is now in the shop.` } })
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  const photoSrc = photo?.preview ?? form.imageUrl.trim()

  // the limits are the same as in ProductRequest
  return (
    <>
      <title>{`${title} | Marketplace`}</title>
      <div className="area-head"><h1>{title}</h1></div>
      {categories.length === 0 && <p className="error">There are no categories yet. The admin has to add one before you can add products.</p>}
      <div className="product-form">
        <form className="panel form" onSubmit={handleSubmit}>
          <label>Name<input name="name" value={form.name} onChange={handleChange} maxLength={255} required /></label>
          <label>
            Category
            <select name="categoryId" value={form.categoryId} onChange={handleChange} required>
              <option value="">Choose a category</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </label>
          <div className="form-row">
            <label>Price in lei<input type="number" name="price" value={form.price} onChange={handleChange} min="0.01" max="99999999.99" step="0.01" required /></label>
            <label>How many you have<input type="number" name="stock" value={form.stock} onChange={handleChange} min="0" max="2147483647" step="1" required /></label>
          </div>
          <PhotoPicker
            src={photoSrc}
            link={form.imageUrl}
            preparing={preparing}
            onPreparing={setPreparing}
            onPhoto={(blob) => changePhoto(blob)}
            onLink={(link) => changePhoto(null, link)}
            onRemove={() => changePhoto(null)}
          />
          <label>Description<textarea name="description" rows={5} value={form.description} onChange={handleChange} maxLength={2000} /></label>
          {error && <p className="error" role="alert">{error}</p>}
          <div className="form-buttons">
            <button className="button" disabled={saving || preparing}>{saving ? 'Saving…' : product.id ? 'Save changes' : 'Add to the shop'}</button>
            <Link to="/seller/products" className="button button-light">Go back</Link>
          </div>
        </form>

        <aside className="preview">
          <h2>How buyers will see it</h2>
          <div className="card">
            {/* key: try again when the address changes */}
            <div className="card-photo"><ProductImage key={photoSrc} src={photoSrc} /></div>
            <h3>{form.name || 'Product name'}</h3>
            <Price amount={Number(form.price) || 0} />
          </div>
        </aside>
      </div>
    </>
  )
}
