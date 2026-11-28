import Avatar from './Avatar.jsx';
import './CommunitySidebar.css';

export default function CommunitySidebar({ user, people, onFollow, onDiscover }) {
  return <aside className="right-rail"><div className="right-head"><span className="eyebrow">YOUR CORNER</span><span className="live-indicator"><i /> Just for you</span></div>
    <section className="mini-profile card"><div className="mini-profile-top"><Avatar name={user.displayName} seed={user.id} /><div><div className="mini-profile-name">{user.displayName}</div><div className="mini-profile-handle">@{user.username}</div></div></div><p className="mini-bio">{user.bio || 'Making room for good conversations.'}</p><div className="stat-row"><div className="stat"><strong>{user.postCount}</strong><span>POSTS</span></div><div className="stat"><strong>{user.followerCount}</strong><span>FOLLOWERS</span></div><div className="stat"><strong>{user.followingCount}</strong><span>FOLLOWING</span></div></div></section>
    <section className="suggestions"><div className="section-head"><div><span className="eyebrow">GOOD PEOPLE</span><h2>Meet someone new</h2></div><button className="text-button" onClick={onDiscover}>See all</button></div><div className="suggestion-list">{people.length ? people.map((person, index) => <div className="person-row" key={person.id}><Avatar name={person.displayName} seed={person.id + index} /><div className="person-info"><strong>{person.displayName}</strong><span>@{person.username}</span></div><button className={`follow-button ${person.followedByMe ? 'following' : ''}`} onClick={() => onFollow(person)}>{person.followedByMe ? 'Following' : '+ Follow'}</button></div>) : <p className="suggestion-empty">Your room is just getting started. Invite someone in by sharing your profile.</p>}</div></section>
    <div className="right-note"><span>✳</span> Built for the little moments that bring us closer.</div><footer>Privacy · Community guidelines<br /><span>Made with care <b>♥</b></span></footer>
  </aside>;
}
