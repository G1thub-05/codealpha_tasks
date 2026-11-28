import { useEffect, useMemo, useState } from 'react'
import { ArrowLeft, ArrowRight, Minus, Plus, ShoppingBag, Trash2, X, TicketPercent } from 'lucide-react'
import { formatPrice, placeOrder, validateCoupon } from '../services/api'
import '../styles/cart-drawer.css'
import '../styles/cart-glass.css'

export default function CartDrawer({ cart, user, onClose, onChange, onAuth, onOrderPlaced, initialCouponCode='' }) {
  const [checkout,setCheckout]=useState(false)
  const [form,setForm]=useState({name:user?.name||'',address:''})
  const [error,setError]=useState('')
  const [busy,setBusy]=useState(false)
  const [couponCode,setCouponCode]=useState(initialCouponCode)
  const [couponPercent,setCouponPercent]=useState(0)
  const [couponMessage,setCouponMessage]=useState('')
  const total=useMemo(()=>cart.reduce((sum,line)=>sum+line.product.price*line.quantity,0),[cart])
  const discount=Math.round(total*couponPercent)/100
  const shipping=total>=15000||total===0?0:99
  const grandTotal=Math.max(0,total-discount+shipping)

  useEffect(()=>{const key=e=>e.key==='Escape'&&onClose();window.addEventListener('keydown',key);document.body.style.overflow='hidden';return()=>{window.removeEventListener('keydown',key);document.body.style.overflow=''}},[onClose])
  async function applyCoupon(){setCouponMessage('');try{const result=await validateCoupon(couponCode,total);if(!result.valid){setCouponPercent(0);setCouponMessage(result.message);return}setCouponPercent(result.discountPercent);setCouponCode(result.code);setCouponMessage(result.message)}catch(err){setCouponPercent(0);setCouponMessage(err.message)}}
  async function submit(e){e.preventDefault();if(!user){onAuth();return}setBusy(true);setError('');try{const order=await placeOrder({name:form.name,address:form.address,items:cart.map(line=>({productId:line.product.id,quantity:line.quantity})),couponCode:couponPercent?couponCode:null});onOrderPlaced(order)}catch(err){setError(err.message)}finally{setBusy(false)}}

  return <div className="drawer-scrim" onClick={onClose}><aside className="cart-drawer" onClick={e=>e.stopPropagation()} aria-label="Shopping bag">
    <header className="cart-drawer__header"><div><p className="eyebrow">YOUR SHOPPING BAG</p><h2>{checkout?'Checkout':`Your bag (${cart.reduce((n,x)=>n+x.quantity,0)})`}</h2></div><button className="modal-close" onClick={onClose} aria-label="Close bag"><X/></button></header>
    {!checkout ? <>{cart.length===0?<div className="cart-empty"><ShoppingBag size={34}/><h3>Your bag is waiting.</h3><p>Find something you’ll love to use every day.</p><button className="button-dark" onClick={onClose}>KEEP SHOPPING <ArrowRight size={15}/></button></div>:<>
      <div className="cart-lines">{cart.map(({product,quantity})=><article className="cart-line" key={product.id}><img src={product.imageUrl} alt=""/><div className="cart-line__info"><p className="cart-line__category">{product.category}</p><h3>{product.name}</h3><p className="cart-line__price">{formatPrice(product.price*quantity)}</p><div className="cart-quantity"><button onClick={()=>onChange(product.id,quantity-1)} aria-label="Decrease quantity"><Minus size={13}/></button><span>{quantity}</span><button onClick={()=>onChange(product.id,quantity+1)} aria-label="Increase quantity"><Plus size={13}/></button></div></div><button className="cart-line__remove" onClick={()=>onChange(product.id,0)} aria-label={`Remove ${product.name}`}><Trash2 size={16}/></button></article>)}</div>
      <div className="cart-drawer__footer"><div className="shipping-note">{total>=15000?'Free shipping unlocked!':`You’re ${formatPrice(15000-total)} away from free shipping.`}<span className="shipping-meter"><i style={{width:`${Math.min(100,total/15000*100)}%`}}/></span></div>
        <div className="coupon-box"><label><TicketPercent size={15}/><input value={couponCode} onChange={e=>{setCouponCode(e.target.value);setCouponPercent(0);setCouponMessage('')}} placeholder="Promo code" aria-label="Promo code"/></label><button onClick={applyCoupon}>Apply</button></div>{couponMessage&&<p className={`coupon-message ${couponPercent?'is-valid':''}`}>{couponMessage}</p>}
        <div className="cart-total"><span>Subtotal</span><b>{formatPrice(total)}</b></div>{couponPercent>0&&<div className="cart-total cart-total--discount"><span>{couponCode} discount</span><b>−{formatPrice(discount)}</b></div>}<div className="cart-total cart-total--shipping"><span>Shipping</span><span>{shipping===0?'Free':formatPrice(shipping)}</span></div><div className="cart-total cart-total--grand"><span>Total</span><b>{formatPrice(grandTotal)}</b></div>
        <button className="button-dark cart-checkout" onClick={()=>user?setCheckout(true):onAuth()}>CONTINUE TO CHECKOUT <ArrowRight size={16}/></button><p className="cart-secure">Safe checkout · Fast delivery across India</p></div>
    </>}</> : <form className="checkout-form" onSubmit={submit}><button type="button" className="checkout-back" onClick={()=>setCheckout(false)}><ArrowLeft size={15}/> BACK TO YOUR BAG</button><p className="checkout-label">SHIPPING DETAILS</p><label>Full name<input required autoComplete="name" value={form.name} onChange={e=>setForm({...form,name:e.target.value})} placeholder="Your name"/></label><label>Delivery address<textarea required rows="3" value={form.address} onChange={e=>setForm({...form,address:e.target.value})} placeholder="Street, city, postcode"/></label><div className="checkout-summary"><span>{cart.reduce((n,x)=>n+x.quantity,0)} {cart.reduce((n,x)=>n+x.quantity,0)===1?'item':'items'} · Total</span><b>{formatPrice(grandTotal)}</b></div>{error&&<p className="checkout-error">{error}</p>}<button className="button-dark cart-checkout" disabled={busy}>{busy?'PLACING YOUR ORDER…':<>PLACE ORDER — {formatPrice(grandTotal)} <ArrowRight size={16}/></>}</button><p className="cart-secure">Demo checkout · No payment is collected.</p></form>}
  </aside></div>
}
