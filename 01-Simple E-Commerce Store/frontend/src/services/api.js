const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api'
export const formatPrice = (amount) => `₹${Number(amount).toLocaleString('en-IN', { maximumFractionDigits: 0 })}`

export async function request(path, options = {}) {
  const response = await fetch(`${BASE}${path}`, {
    ...options,
    credentials: 'include',
    headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers },
  })
  if (!response.ok) {
    const body = await response.json().catch(() => ({}))
    throw new Error(body.detail || body.message || body.error || (response.status === 401 ? 'Please sign in to continue.' : 'Something went wrong. Please try again.'))
  }
  return response.status === 204 ? null : response.json()
}

export const getProducts = (category) => request(`/products${category && !['All', 'All Categories'].includes(category) ? `?category=${encodeURIComponent(category)}` : ''}`)
export const getCategories = () => request('/categories')
export const getDeals = () => request('/deals/today')
export const getFeaturedReviews = () => request('/reviews/featured')
export const subscribeNewsletter = (email) => request('/newsletter/subscribe', { method: 'POST', body: JSON.stringify({ email }) })
export const validateCoupon = (code, subtotal) => request('/coupons/validate', { method: 'POST', body: JSON.stringify({ code, subtotal }) })
export const getProduct = (id) => request(`/products/${id}`)
export const signIn = (data) => request('/auth/login', { method: 'POST', body: JSON.stringify(data) })
export const signUp = (data) => request('/auth/register', { method: 'POST', body: JSON.stringify(data) })
export const getMe = () => request('/auth/me')
export const signOut = () => request('/auth/logout', { method: 'POST' })
export const placeOrder = (data) => request('/orders', { method: 'POST', body: JSON.stringify(data) })
