import Avatar from './Avatar.jsx';
import './FeedPost.css';

function relativeTime(iso) {
  const seconds = Math.max(0, Math.floor((Date.now() - new Date(iso).getTime()) / 1000));
  if (seconds < 60) return 'just now';
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`;
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`;
  if (seconds < 604800) return `${Math.floor(seconds / 86400)}d ago`;
  return new Date(iso).toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}

export default function FeedPost({ post, commentsOpen, onLike, onToggleComments, comment, onCommentChange, onCommentSubmit }) {
  const postAuthor = post.author || {};
  const postAuthorName = postAuthor.displayName || postAuthor.username || 'Unknown user';
  return <article className="post-card card"><div className="post-top"><Avatar name={postAuthorName} seed={postAuthor.id} /><div className="post-author"><strong>{postAuthorName}</strong><span>@{postAuthor.username || 'unknown'} <span className="post-time">· {relativeTime(post.createdAt)}</span></span></div></div>
    <div className="post-copy">{post.content}</div><div className="post-actions"><button className={`post-action ${post.likedByMe ? 'liked' : ''}`} onClick={() => onLike(post)} aria-label={post.likedByMe ? 'Unlike post' : 'Like post'}><span className="action-icon">{post.likedByMe ? '♥' : '♡'}</span>{post.likeCount} {post.likeCount === 1 ? 'like' : 'likes'}</button><button className="post-action" onClick={onToggleComments}><span className="action-icon">▱</span>{post.comments.length} {post.comments.length === 1 ? 'reply' : 'replies'}</button></div>
    {commentsOpen && <div className="comments">{post.comments.map(item => {
      const username = item.author?.username || 'unknown';
      const authorName = item.author?.displayName || username;
      return <div className="comment" key={item.id}><Avatar name={authorName} seed={username.length} /><div className="comment-bubble"><strong>{authorName} <span style={{ fontWeight: 400, color: '#999' }}>@{username}</span></strong>{item.content}</div></div>;
    })}<form className="comment-form" onSubmit={onCommentSubmit}><input maxLength="500" required placeholder="Add something kind…" aria-label="Write a comment" value={comment} onChange={event => onCommentChange(event.target.value)} /><button>Reply</button></form></div>}
  </article>;
}
