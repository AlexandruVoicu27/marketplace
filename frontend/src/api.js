// The only file that talks to the backend.
// Usage: await api('/cart/items', { method: 'POST', body: { productId: 1, quantity: 2 } })
export async function api(path, { method = 'GET', body } = {}) {
  const isFile = body instanceof FormData   // a photo; the browser writes the Content-Type itself
  let response
  try {
    response = await fetch('/api' + path, {
      method,
      headers: body && !isFile ? { 'Content-Type': 'application/json' } : {},
      body: body && !isFile ? JSON.stringify(body) : body,
    })
  } catch {
    throw new ApiError(0, "Can't reach the server. Check your connection and try again.")
  }

  // 204 No Content (logout, empty cart) has no body
  const text = await response.text()
  const data = text ? readJson(text) : null

  if (!response.ok) {
    // the session ended: tell ShopContext, so the site stops showing you as logged in
    if (response.status === 401 && !path.startsWith('/auth/')) {
      window.dispatchEvent(new Event('session-ended'))
    }
    // the message comes from ErrorResponse in the backend
    throw new ApiError(response.status, data?.message ?? 'The server is not answering. Is the backend running?')
  }
  return data
}

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

function readJson(text) {
  try {
    return JSON.parse(text)
  } catch {
    return null
  }
}
