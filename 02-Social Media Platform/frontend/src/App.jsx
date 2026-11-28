import { useEffect, useState } from 'react';
import Avatar from './components/Avatar.jsx';
import CommunitySidebar from './components/CommunitySidebar.jsx';
import Composer from './components/Composer.jsx';
import FeedPost from './components/FeedPost.jsx';
import LeftSidebar from './components/LeftSidebar.jsx';

const API = import.meta.env.VITE_API_BASE_URL || '/api';

export default function App() {
  const [token, setToken] = useState(() => localStorage.getItem('commonroom-token'));
  const [me, setMe] = useState(null);
  const [loadError, setLoadError] = useState('');
  const [toast, setToast] = useState('');
  const [posts, setPosts] = useState([]);
  const [people, setPeople] = useState([]);
  const [postText, setPostText] = useState('');
  const [commentText, setCommentText] = useState({});
  const [openComments, setOpenComments] = useState({});
  const [profileView, setProfileView] = useState(false);
  const [activeNav, setActiveNav] = useState('feed');
  const [busy, setBusy] = useState(false);

  async function api(path, options = {}, authToken = token) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    if (authToken) headers.Authorization = `Bearer ${authToken}`;
    let response;
    try {
      response = await fetch(API + path, { ...options, headers });
    } catch {
      throw new Error('Backend se connection nahi ho raha. Pehle Spring Boot backend ko port 8080 par start karke dobara try karein.');
    }
    if (!response.ok) {
      const responseText = await response.text();
      let message = `API returned HTTP ${response.status}.`;
      try { const data = JSON.parse(responseText); message = data.detail || data.message || data.title || message; }
      catch { if (responseText) message += ` ${responseText.slice(0, 180)}`; }
      throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
  }

  function notify(message) { setToast(message); window.clearTimeout(notify.timer); notify.timer = window.setTimeout(() => setToast(''), 2400); }
  async function refreshMe() { const user = await api('/me'); setMe(user); return user; }
  async function loadFeed() { setPosts(await api('/feed')); }
  async function loadPeople() { setPeople(await api('/users')); }

  async function enterApp(authToken) {
    const [user, feed, community] = await Promise.all([
      api('/me', {}, authToken), api('/feed', {}, authToken), api('/users', {}, authToken),
    ]);
    setMe(user); setPosts(feed); setPeople(community);
  }

  useEffect(() => {
    let active = true;
    async function startGuestMode() {
      const savedToken = localStorage.getItem('commonroom-token');
      if (savedToken) {
        try { await enterApp(savedToken); if (active) { setToken(savedToken); return; } }
        catch { localStorage.removeItem('commonroom-token'); }
      }
      try {
        const guest = await api('/guest', { method: 'POST' }, null);
        localStorage.setItem('commonroom-token', guest.token);
        await enterApp(guest.token);
        if (active) { setToken(guest.token); setLoadError(''); }
      } catch (error) { if (active) setLoadError(error.message); }
    }
    startGuestMode();
    return () => { active = false; };
  }, []);

  async function submitPost(event) {
    event.preventDefault(); const content = postText.trim(); if (!content) return; setBusy(true);
    try {
      await api('/posts', { method: 'POST', body: JSON.stringify({ content }) }); setPostText('');
      await Promise.all([loadFeed(), refreshMe()]); notify('Your thought is out in the world.');
    } catch (error) { notify(error.message); } finally { setBusy(false); }
  }

  async function toggleLike(post) {
    try { await api(`/posts/${post.id}/like`, { method: post.likedByMe ? 'DELETE' : 'POST' }); await loadFeed(); }
    catch (error) { notify(error.message); }
  }

  async function submitComment(event, postId) {
    event.preventDefault(); const content = (commentText[postId] || '').trim(); if (!content) return;
    try {
      await api(`/posts/${postId}/comments`, { method: 'POST', body: JSON.stringify({ content }) });
      setCommentText({ ...commentText, [postId]: '' }); setOpenComments({ ...openComments, [postId]: true }); await loadFeed();
    } catch (error) { notify(error.message); }
  }

  async function toggleFollow(person) {
    try {
      const following = !person.followedByMe;
      await api(`/users/${encodeURIComponent(person.username)}/follow`, { method: following ? 'POST' : 'DELETE' });
      setPeople(people.map(item => item.username === person.username ? { ...item, followedByMe: following } : item));
      await refreshMe(); notify(following ? `You’re now following ${person.displayName}.` : 'You unfollowed them.');
    } catch (error) { notify(error.message); }
  }

  async function editProfile() {
    const displayName = window.prompt('Your display name', me.displayName); if (displayName === null) return;
    const bio = window.prompt('A little about you', me.bio || ''); if (bio === null) return;
    try { setMe(await api('/me', { method: 'PUT', body: JSON.stringify({ displayName, bio }) })); notify('Profile updated.'); }
    catch (error) { notify(error.message); }
  }

  function navigate(section) {
    setActiveNav(section); setProfileView(section === 'profile');
    if (section === 'feed') loadFeed();
    if (section === 'discover') loadPeople();
  }

  if (!me) return <main className="guest-loading"><span className="brand-mark">c</span><h1>{loadError ? 'Could not connect' : 'Opening your corner…'}</h1><p>{loadError || 'Starting a guest session. No login needed.'}</p>{loadError && <button className="button button-primary" onClick={() => window.location.reload()}>Try again</button>}</main>;

  const dateLabel = new Intl.DateTimeFormat('en', { weekday: 'long', month: 'long', day: 'numeric' }).format(new Date()).toUpperCase();
  return <div className="app-shell">
    <LeftSidebar active={activeNav} onNavigate={navigate} />
    <main className="main-column">
      <header className="topbar"><div><div className="eyebrow">{dateLabel}</div><h1>{profileView ? 'Your profile' : activeNav === 'discover' ? 'Find your people' : 'Your home feed'}</h1></div><button className="mobile-avatar" aria-label="Profile" onClick={() => setProfileView(!profileView)}>{initials(me.displayName)}</button></header>
      {profileView && <section className="profile-banner"><Avatar name={me.displayName} seed={me.id} /><div><h2>{me.displayName}</h2><p>@{me.username} · {me.followerCount} followers</p></div><button className="button" onClick={editProfile}>Edit profile</button></section>}
      <Composer user={me} value={postText} onChange={setPostText} onSubmit={submitPost} busy={busy} />
      <div className="feed-heading"><div><span className="eyebrow">THE LATEST</span><h2>From your community</h2></div><button className="icon-button" aria-label="Refresh feed" title="Refresh" onClick={() => loadFeed()}>↻</button></div>
      {posts.length > 0 ? <section className="feed-list" aria-live="polite">{posts.map(post => <FeedPost key={post.id} post={post} commentsOpen={!!openComments[post.id]} onLike={toggleLike} onToggleComments={() => setOpenComments({ ...openComments, [post.id]: !openComments[post.id] })} comment={commentText[post.id] || ''} onCommentChange={value => setCommentText({ ...commentText, [post.id]: value })} onCommentSubmit={event => submitComment(event, post.id)} />)}</section> : <div className="empty-state"><span className="empty-icon">✳</span><h3>Your feed is a blank canvas.</h3><p>Say hello with a post, or find a few people to follow.</p><button className="button button-secondary" onClick={() => { navigate('discover'); document.querySelector('.suggestions')?.scrollIntoView({ behavior: 'smooth', block: 'center' }); }}>Find your people <span>↗</span></button></div>}
    </main>
    <CommunitySidebar user={me} people={people} onFollow={toggleFollow} onDiscover={() => navigate('discover')} />
    <div className={`toast ${toast ? 'visible' : ''}`} role="status">{toast}</div>
  </div>;
}

function initials(name = '?') { return (typeof name === 'string' ? name : '').trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase() || '?'; }
