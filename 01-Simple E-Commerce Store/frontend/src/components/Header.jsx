import { Search, ShoppingBag, UserRound, X, LogOut, Heart, ChevronDown } from 'lucide-react'
import '../styles/header.css'

export default function Header({ count, user, onCart, onAuth, onLogout, query, onSearch }) {
  return <header className="site-header">
    <a className="brand" href="#top" aria-label="GlassMart home"><span className="brand__symbol"><ShoppingBag size={21}/></span><span>GlassMart</span></a>
    <nav className="main-nav"><a className="main-nav__active" href="#top">Home</a><a href="#trending">Shop</a><a href="#categories">Categories <ChevronDown size={14}/></a><a href="#deals">Deals</a><a href="#footer">About</a><a href="mailto:hello@glassmart.example">Contact</a></nav>
    <div className="header-actions"><label className="search-box"><Search size={17}/><input value={query} onChange={(e) => onSearch(e.target.value)} placeholder="Search products, brands..." aria-label="Search products"/>{query && <button onClick={() => onSearch('')} aria-label="Clear search"><X size={14}/></button>}</label>
      <a className="icon-button wishlist-button" href="#collection" aria-label="Browse favourites"><Heart size={20}/></a>
      {user ? <button className="account-button" onClick={onLogout} title={`Signed in as ${user.name}`}><UserRound size={17}/><span>{user.name.split(' ')[0]}</span><LogOut size={14}/></button> : <button className="icon-button account-icon" aria-label="Sign in" onClick={onAuth}><UserRound size={19}/></button>}
      <button className="icon-button bag-button" aria-label={`Open bag, ${count} items`} onClick={onCart}><ShoppingBag size={19}/><span>Bag</span><b>{count}</b></button>
    </div>
  </header>
}
