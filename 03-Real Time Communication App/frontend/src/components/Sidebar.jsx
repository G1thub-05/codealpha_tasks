import { Video, Home, MessageCircle, Folder, PenLine, Settings, Headphones, ChevronDown } from 'lucide-react'

const links = [
  { label: 'Overview', key: 'overview', icon: Home },
  { label: 'Meetings', key: 'meetings', icon: Video },
  { label: 'Messages', key: 'chat', icon: MessageCircle },
  { label: 'Files', key: 'files', icon: Folder },
  { label: 'Whiteboard', key: 'whiteboard', icon: PenLine },
]

export default function Sidebar({ onNavigate, activeSection, user, collapsed = false }) {
  return <aside className={`sidebar ${collapsed?'sidebar-collapsed':''}`}>
    <button className="brand" onClick={() => onNavigate('overview')}><span className="brand-mark"><Video size={19} fill="currentColor" /></span><span>Aero<span className="brand-soft">Meet</span></span></button>
    <button className="workspace-switch" onClick={() => onNavigate('overview')}><span className="workspace-avatar">A</span><span className="workspace-copy"><b>Acme Studio</b><small>Team workspace</small></span><ChevronDown size={15} /></button>
    <p className="nav-label">WORKSPACE</p>
    <nav className="nav-list">{links.map(({ label, key, icon: Icon }) => <button key={key} className={`nav-item ${activeSection===key?'active':''}`} onClick={() => onNavigate(key)} title={label}><Icon size={18} /><span>{label}</span></button>)}</nav>
    <div className="sidebar-bottom">
      <button className={`nav-item support-link ${activeSection==='settings'?'active':''}`} onClick={() => onNavigate('settings')}><Headphones size={18} /><span>Help & settings</span></button>
      <div className="profile"><div className="profile-avatar">{user?.name?.[0]?.toUpperCase()||'U'}<span className="online-dot" /></div><div className="profile-copy"><b>{user?.name||'Your account'}</b><small>{user?.email||'Signed in'}</small></div><button className="profile-settings" onClick={() => onNavigate('settings')} aria-label="Settings"><Settings size={17}/></button></div></div>
  </aside>
}
