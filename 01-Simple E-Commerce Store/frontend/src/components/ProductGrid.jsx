import { useState } from 'react'
import { ArrowUpRight, ShoppingCart, Heart } from 'lucide-react'
import { formatPrice } from '../services/api.js'
import '../styles/product-grid.css'
export default function ProductGrid({ products, onAdd, onSelect }) {
  const [favorites, setFavorites] = useState([])
  function toggleFavorite(id) { setFavorites(current => current.includes(id) ? current.filter(item => item !== id) : [...current, id]) }
  return <div className="product-grid">{products.map((product, index) => <article className={`product-card product-card--${index % 4}`} key={product.id}>
    <div className="product-card__visual"><button className="product-card__image" onClick={() => onSelect(product)} aria-label={`View ${product.name}`}><img src={product.imageUrl} alt={product.name} loading="lazy"/><span className="product-card__view">QUICK VIEW <ArrowUpRight size={15}/></span></button>{product.badge && <span className="product-card__badge">{product.badge === 'BESTSELLER' ? 'BESTSELLER' : product.badge}</span>}<button className={`product-card__favorite ${favorites.includes(product.id) ? 'is-favorite' : ''}`} onClick={() => toggleFavorite(product.id)} aria-label={`${favorites.includes(product.id) ? 'Remove' : 'Add'} ${product.name} ${favorites.includes(product.id) ? 'from' : 'to'} favourites`}><Heart size={18} fill={favorites.includes(product.id) ? 'currentColor' : 'none'}/></button></div>
    <div className="product-card__meta"><div><p className="product-card__category">{product.category}</p><button className="product-card__name" onClick={() => onSelect(product)}>{product.name}</button><div className="product-card__rating"><span>★</span> {Number(product.rating).toFixed(1)} <small>({Number(product.reviewCount||0)>=1000?`${(Number(product.reviewCount)/1000).toFixed(1)}k`:Number(product.reviewCount||0)} reviews)</small></div></div><div className="product-card__prices"><span className="product-card__price">{formatPrice(product.price)}</span>{product.compareAtPrice>product.price&&<del>{formatPrice(product.compareAtPrice)}</del>}</div></div>
    <div className="product-card__bottom"><button className="quick-add" onClick={() => onAdd(product)} aria-label={`Add ${product.name} to bag`}><ShoppingCart size={16}/></button></div>
  </article>)}</div>
}
