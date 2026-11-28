import './LeftSidebar.css';

export default function LeftSidebar({ active, onNavigate }) {
  return <aside className="left-rail"><a className="brand" href="#feed" onClick={e => { e.preventDefault(); onNavigate('feed'); }}><span className="brand-mark">c</span> commonroom</a><nav className="main-nav">
    <a className={`nav-link ${active === 'feed' ? 'active' : ''}`} href="#feed" onClick={e => { e.preventDefault(); onNavigate('feed'); }}><span className="nav-icon">⌂</span> Home {active === 'feed' && <span className="nav-dot" />}</a>
    <a className={`nav-link ${active === 'discover' ? 'active' : ''}`} href="#discover" onClick={e => { e.preventDefault(); onNavigate('discover'); }}><span className="nav-icon">◉</span> Discover</a>
    <a className={`nav-link ${active === 'profile' ? 'active' : ''}`} href="#profile" onClick={e => { e.preventDefault(); onNavigate('profile'); }}><span className="nav-icon">▤</span> My profile</a>
  </nav><div className="rail-bottom"><div className="quiet-card"><span className="quiet-spark">✳</span><strong>Guest mode</strong><p>You’re here as a guest. No account or login needed.</p></div></div></aside>;
}
