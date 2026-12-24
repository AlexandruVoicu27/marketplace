import { useEffect, useState } from 'react'
import { Link, useLocation, useSearchParams } from 'react-router-dom'
import { api } from '../api.js'
import ProductCard from '../components/ProductCard.jsx'
import ProductImage from '../components/ProductImage.jsx'
import { useShop } from '../ShopContext.jsx'

const PAGE_SIZE = 12

const PRICES = [
  { label: 'Any price', min: '', max: '' },
  { label: 'Up to 100 lei', min: '', max: '100' },
  { label: '100 to 300 lei', min: '100', max: '300' },
  { label: '300 to 1.000 lei', min: '300', max: '1000' },
  { label: 'Over 1.000 lei', min: '1000', max: '' },
]

// these values are the ones CatalogService.toSort() knows
const SORTS = [
  { label: 'Newest', value: 'newest' },
  { label: 'Price: low to high', value: 'price_asc' },
  { label: 'Price: high to low', value: 'price_desc' },
  { label: 'Name: A to Z', value: 'name_asc' },
]

export default function CatalogPage() {
  const { user, categories } = useShop()
  // The filters live in the address (/?categoryId=2&sort=price_asc),
  // so Back, Refresh and sharing the link all work
  const [params, setParams] = useSearchParams()
  const location = useLocation()
  const [result, setResult] = useState(null)   // PageResponse from the backend
  const [error, setError] = useState('')

  const search = params.get('search') ?? ''
  const categoryId = params.get('categoryId') ?? ''
  const minPrice = params.get('minPrice') ?? ''
  const maxPrice = params.get('maxPrice') ?? ''
  const sort = params.get('sort') ?? 'newest'
  const isHome = params.size === 0   // no filters: show the banner too
  const category = categories.find((c) => String(c.id) === categoryId)
  const title = search ? `Results for “${search}”` : category?.name ?? (isHome ? 'New in the shop' : 'All products')

  useEffect(() => {
    let ignore = false   // true when the filters changed again before this answer came
    const query = new URLSearchParams(params)
    query.set('size', PAGE_SIZE)
    api('/products?' + query)
      .then((data) => {
        if (ignore) return
        setResult(data)
        setError('')
      })
      .catch((e) => !ignore && setError(e.message))
    return () => { ignore = true }
  }, [params])

  // change some filters and go back to the first page
  function changeFilters(changes) {
    const next = new URLSearchParams(params)
    next.delete('page')
    for (const [name, value] of Object.entries(changes)) {
      if (value) next.set(name, value)
      else next.delete(name)
    }
    setParams(next)
  }

  function goToPage(number) {
    const next = new URLSearchParams(params)
    next.set('page', number)
    setParams(next)
    window.scrollTo(0, 0)
  }

  return (
    <main className="wrap page">
      <title>{isHome ? 'Marketplace' : `${title} | Marketplace`}</title>
      {location.state?.notice && <p className="notice" role="status">{location.state.notice}</p>}

      <div className="catalog">
        <aside className="panel filters" aria-label="Filters">
          <fieldset>
            <legend>Category</legend>
            {[{ id: '', name: 'All categories' }, ...categories].map((c) => (
              <label key={c.id}>
                <input type="radio" name="category" checked={categoryId === String(c.id)} onChange={() => changeFilters({ categoryId: String(c.id) })} />
                {c.name}
              </label>
            ))}
          </fieldset>
          <fieldset>
            <legend>Price</legend>
            {PRICES.map((p) => (
              <label key={p.label}>
                <input type="radio" name="price" checked={minPrice === p.min && maxPrice === p.max} onChange={() => changeFilters({ minPrice: p.min, maxPrice: p.max })} />
                {p.label}
              </label>
            ))}
          </fieldset>
        </aside>

        <section className="results">
          {isHome && <Banner user={user} products={result?.content ?? []} />}

          <div className="results-head">
            <h1>{title}</h1>
            {result && !error && <span className="muted">{result.totalElements} {result.totalElements === 1 ? 'product' : 'products'}</span>}
            <label className="sort">
              Sort by
              <select value={sort} onChange={(e) => changeFilters({ sort: e.target.value })}>
                {SORTS.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
              </select>
            </label>
          </div>

          {error && <p className="error" role="alert">{error}</p>}

          {!error && result?.content.length === 0 && (
            <div className="panel empty">
              <p>{isHome ? 'There are no products yet.' : 'Nothing matches these filters.'}</p>
              {!isHome && <Link to="/" className="button">Show all products</Link>}
            </div>
          )}

          {!error && result?.content.length > 0 && (
            <>
              <div className="cards">
                {result.content.map((product) => <ProductCard key={product.id} product={product} />)}
              </div>
              {result.totalPages > 1 && (
                <nav className="pages" aria-label="Pages">
                  <button type="button" className="button button-light" disabled={result.first} onClick={() => goToPage(result.page - 1)}>Previous</button>
                  <span>Page {result.page + 1} of {result.totalPages}</span>
                  <button type="button" className="button button-light" disabled={result.last} onClick={() => goToPage(result.page + 1)}>Next</button>
                </nav>
              )}
            </>
          )}
        </section>
      </div>
    </main>
  )
}

// The banner on the first page, with photos of the newest products
function Banner({ user, products }) {
  const withPhoto = products.filter((p) => p.imageUrl).slice(0, 3)
  return (
    <div className="banner">
      <div className="banner-text">
        <p className="banner-title">Everything in one place, from many sellers</p>
        {!user && <Link to="/register" className="button button-yellow">Create account</Link>}
      </div>
      {withPhoto.length > 0 && (
        <div className="banner-photos">
          {withPhoto.map((p) => (
            <Link key={p.id} to={`/products/${p.id}`}><ProductImage src={p.imageUrl} alt={p.name} /></Link>
          ))}
        </div>
      )}
    </div>
  )
}
