import { useEffect, useState } from 'react'
import { ArrowLeft, ArrowRight, Quote, Zap } from 'lucide-react'
import '../styles/store-sections.css'
import '../styles/section-overrides.css'

export function DealCountdown({ deal }) {
  const [left, setLeft] = useState('12:00:00')
  useEffect(() => {
    if (!deal?.endsAt) return
    const update = () => {
      const seconds = Math.max(0, Math.floor((new Date(deal.endsAt).getTime() - Date.now()) / 1000))
      setLeft([Math.floor(seconds / 3600), Math.floor((seconds % 3600) / 60), seconds % 60].map(value => String(value).padStart(2, '0')).join(':'))
    }
    update(); const timer = setInterval(update, 1000); return () => clearInterval(timer)
  }, [deal?.endsAt])
  const [hours, minutes, seconds] = left.split(':')
  return <section className="deals-row section-wrap" id="deals"><div className="deals-row__title"><span className="deals-row__icon"><Zap size={20} fill="currentColor"/></span><h2>Today’s Deals</h2></div><div className="deal-timer"><span>Deal Ends In:</span><b>{hours} h</b><i>:</i><b>{minutes} m</b><i>:</i><b>{seconds} s</b></div><a href="#trending" className="deals-row__view">View All Deals <ArrowRight size={15}/></a></section>
}

export function PromoReviews({ deal, reviews, onShopNow }) {
  const [active,setActive]=useState(0)
  const review=reviews?.length?reviews[active%reviews.length]:null
  return <section className="promo-reviews section-wrap"><div className="welcome-promo"><div className="welcome-promo__gift">🎁</div><div className="welcome-promo__copy"><p>JUST FOR YOU</p><h2>Get Extra 10% Off<br/>on Your First Order</h2><small>Use Code: <b>{deal?.promoCode||'WELCOME10'}</b></small></div><button onClick={onShopNow}>Shop Now <ArrowRight size={15}/></button></div><article className="review-card"><Quote className="review-card__quote" size={25} fill="currentColor"/><div className="review-card__body"><p>{review?.quote||'Great shopping experience! The product quality is excellent and delivery was super fast.'}</p><div className="review-card__person">{review?.avatarUrl&&<img src={review.avatarUrl} alt=""/>}<div><b>{review?.name||'Priya Sharma'}</b><small>{review?.location||'Mumbai'} · <span>★★★★★</span></small></div></div></div><div className="review-card__controls"><button onClick={()=>setActive(value=>(value+(reviews?.length||3)-1)%(reviews?.length||3))} aria-label="Previous review"><ArrowLeft size={15}/></button><button onClick={()=>setActive(value=>(value+1)%(reviews?.length||3))} aria-label="Next review"><ArrowRight size={15}/></button></div></article></section>
}

