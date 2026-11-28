import { useEffect, useMemo, useState } from 'react'
import { getMe, getProducts, getCategories, getDeals, getFeaturedReviews, signIn, signOut, signUp } from './services/api'
import Header from './components/Header.jsx'
import Hero from './components/Hero.jsx'
import ProductGrid from './components/ProductGrid.jsx'
import CategoryStrip from './components/CategoryStrip.jsx'
import ProductModal from './components/ProductModal.jsx'
import CartDrawer from './components/CartDrawer.jsx'
import AuthModal from './components/AuthModal.jsx'
import Toast from './components/Toast.jsx'
import Footer from './components/Footer.jsx'
import { PromoReviews } from './components/StoreSections.jsx'

export default function App() {
  const [products, setProducts] = useState([])
  const [categoryNames, setCategoryNames] = useState([])
  const [deal, setDeal] = useState(null)
  const [reviews, setReviews] = useState([])
  const [promoCode, setPromoCode] = useState('')
  const [category, setCategory] = useState('All Categories')
  const [query, setQuery] = useState('')
  const [cart, setCart] = useState(() => JSON.parse(localStorage.getItem('glassmart-cart') || '[]'))
  const [user, setUser] = useState(null)
  const [cartOpen, setCartOpen] = useState(false)
  const [authOpen, setAuthOpen] = useState(false)
  const [authMode, setAuthMode] = useState('login')
  const [selected, setSelected] = useState(null)
  const [toast, setToast] = useState('')
  const [busy, setBusy] = useState(true)

  useEffect(() => { getMe().then(setUser).catch(() => setUser(null)) }, [])
  useEffect(() => {
    getCategories().then(setCategoryNames).catch(() => {})
    getDeals().then(setDeal).catch(() => {})
    getFeaturedReviews().then(setReviews).catch(() => {})
  }, [])
  useEffect(() => {
    setBusy(true)
    getProducts(category).then(setProducts).catch((error) => showToast(error.message)).finally(() => setBusy(false))
  }, [category])
  useEffect(() => { localStorage.setItem('glassmart-cart', JSON.stringify(cart)) }, [cart])
  useEffect(() => { if (!toast) return; const timer = setTimeout(() => setToast(''), 3000); return () => clearTimeout(timer) }, [toast])

  function showToast(message) { setToast(message) }
  function addToCart(product, quantity = 1) {
    setCart((current) => {
      const found = current.find((line) => line.product.id === product.id)
      return found ? current.map((line) => line.product.id === product.id ? { ...line, quantity: line.quantity + quantity } : line) : [...current, { product, quantity }]
    })
    showToast(`${product.name} added to your bag`)
  }
  function changeQuantity(id, quantity) {
    setCart((current) => quantity <= 0 ? current.filter((line) => line.product.id !== id) : current.map((line) => line.product.id === id ? { ...line, quantity } : line))
  }
  const filtered = useMemo(() => products.filter((product) => `${product.name} ${product.category}`.toLowerCase().includes(query.toLowerCase())), [products, query])
  const count = cart.reduce((sum, line) => sum + line.quantity, 0)

  async function authenticate(payload, mode) {
    const profile = mode === 'register' ? await signUp(payload) : await signIn(payload)
    setUser(profile); setAuthOpen(false); showToast(`Welcome${mode === 'register' ? '' : ' back'}, ${profile.name.split(' ')[0]}`)
  }
  async function logout() { await signOut(); setUser(null); showToast('You have signed out') }

  return <>
    <Header count={count} user={user} onCart={() => setCartOpen(true)} onAuth={() => { setAuthMode('login'); setAuthOpen(true) }} onLogout={logout} query={query} onSearch={setQuery} />
    <main>
      <Hero deal={deal} onExplore={() => document.getElementById('collection')?.scrollIntoView({ behavior: 'smooth' })} />
      <section className="section-wrap category-nav" id="categories"><CategoryStrip active={category} onChange={setCategory} categoryNames={categoryNames}/></section>
      <section className="collection section-wrap" id="collection">
        <div className="collection__products-heading" id="trending"><div><p className="eyebrow">CUSTOMER FAVOURITES</p><h3>Trending Products <span>✳</span></h3></div><button onClick={() => { setCategory('All Categories'); setQuery('') }}>View All <span>→</span></button></div>
        {busy ? <div className="loading">Gathering the good things<span>…</span></div> : <ProductGrid products={filtered} onAdd={addToCart} onSelect={setSelected} />}
        {!busy && !filtered.length && <div className="empty-results"><span>⌕</span><p>No products found for “{query}”</p><button onClick={() => { setQuery(''); setCategory('All Categories') }}>See everything</button></div>}
      </section>
      <PromoReviews deal={deal} reviews={reviews} onShopNow={() => {setPromoCode(deal?.promoCode||'WELCOME10');document.getElementById('trending')?.scrollIntoView({behavior:'smooth'})}}/>
    </main>
    <Footer />
    {cartOpen && <CartDrawer cart={cart} user={user} initialCouponCode={promoCode} onClose={() => setCartOpen(false)} onChange={changeQuantity} onAuth={() => { setCartOpen(false); setAuthMode('login'); setAuthOpen(true) }} onOrderPlaced={(order) => { setCart([]); setCartOpen(false); setPromoCode(''); showToast(`Order #${order.id} placed. Thank you!`) }} />}
    {authOpen && <AuthModal mode={authMode} onMode={setAuthMode} onClose={() => setAuthOpen(false)} onSubmit={authenticate} />}
    {selected && <ProductModal product={selected} onClose={() => setSelected(null)} onAdd={(product, qty) => { addToCart(product, qty); setSelected(null) }} />}
    <Toast message={toast} />
  </>
}
