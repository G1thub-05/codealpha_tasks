import { useEffect, useState } from 'react'
import { ArrowRight, Clock3, Sparkles, Tag } from 'lucide-react'
import '../styles/hero.css'

export default function Hero({ onExplore, deal }) {
  const [timeLeft, setTimeLeft] = useState(null)

  useEffect(() => {
    if (!deal?.endsAt) return
    const update = () => {
      const seconds = Math.max(0, Math.floor((new Date(deal.endsAt).getTime() - Date.now()) / 1000))
      setTimeLeft([Math.floor(seconds / 3600), Math.floor((seconds % 3600) / 60), seconds % 60])
    }
    update()
    const timer = setInterval(update, 1000)
    return () => clearInterval(timer)
  }, [deal?.endsAt])

  return (
    <section className="hero" id="top">
      <div className="hero__copy">
        <div className="hero__eyebrow"><span className="hero__eyebrow-icon"><Sparkles size={15}/></span> Tech for a Better Everyday</div>
        <h1>Make Room for<br/><em>Something Better.</em></h1>
        <p className="hero__sub">The tech you love, the little upgrades you need.<br className="desktop-break"/> Great finds, delivered right to your door.</p>
        {timeLeft && <div className="hero__countdown" aria-label="Deal countdown">
          <Clock3 size={20}/><span>Deal ends in:</span>
          <b>{timeLeft[0]}h</b><i>:</i><b>{String(timeLeft[1]).padStart(2, '0')}m</b><i>:</i><b>{String(timeLeft[2]).padStart(2, '0')}s</b>
        </div>}
        <div className="hero__actions">
          <button className="hero__cta" onClick={onExplore}>Explore Collection <ArrowRight size={19}/></button>
          <button className="hero__secondary" onClick={onExplore}><Tag size={17}/> Today’s Deals</button>
        </div>
      </div>

      <div className="hero__visual">
        <div className="hero__visual-glow"/>
        <div className="hero__visual-orbit hero__visual-orbit--one"/>
        <div className="hero__visual-orbit hero__visual-orbit--two"/>
        <img className="hero__product-art" src="/images/hero-tech.png" alt="Laptop, headphones, smartwatch, smartphone and wireless earbuds"/>
        <div className="hero__deal"><Tag size={20}/><span>Up to <b>50% off</b></span></div>
        <div className="hero__pagination" aria-label="Slide 1 of 4"><b/><i/><i/><i/></div>
      </div>
    </section>
  )
}
