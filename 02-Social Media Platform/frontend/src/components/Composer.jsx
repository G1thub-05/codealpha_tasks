import Avatar from './Avatar.jsx';
import './Composer.css';

export default function Composer({ user, value, onChange, onSubmit, busy }) {
  return <section className="composer card"><Avatar name={user.displayName} seed={user.id} className="avatar-purple" /><form className="composer-form" onSubmit={onSubmit}><label className="composer-label" htmlFor="post-content">What’s on your mind?</label><textarea id="post-content" maxLength="1200" placeholder="Share a thought, a tiny win, or a question…" required value={value} onChange={e => onChange(e.target.value)} /><div className="composer-bottom"><span><span className="composer-spark">✳</span> Good conversations welcome</span><button className="button button-primary" disabled={busy}>Share a thought <span>↗</span></button></div></form></section>;
}
