import { Mic, MicOff, MoreHorizontal, VideoOff } from 'lucide-react'

export default function MeetingTile({ person, local = false, stream, speaking = false }) {
  const initials=person.name.split(/\s+/).filter(Boolean).slice(0,2).map(part=>part[0]).join('').toUpperCase()
  return <article className={`meeting-tile ${speaking ? 'speaking' : ''} ${local ? 'local-tile' : ''} ${stream ? 'has-video' : 'camera-off'}`}>
    {stream ? <video ref={node => { if (node && node.srcObject !== stream) node.srcObject = stream }} autoPlay playsInline muted={local} /> : <div className="tile-placeholder"><span className="placeholder-avatar">{initials||'?'}</span><span className="placeholder-status"><VideoOff size={14}/>{local?'Turn on your camera':'Camera is off'}</span></div>}
    <button className="tile-more" aria-label={`More options for ${person.name}`}><MoreHorizontal size={19}/></button>
    {local && <div className="you-chip">YOU</div>}
    {person.handRaised && <div className="tile-hand-badge" aria-label="Hand raised">✋ Hand raised</div>}
    <div className="tile-caption"><span className="tiny-mic">{person.muted ? <MicOff size={13} /> : <Mic size={13} />}</span><span>{person.name}</span>{local && <small>(You)</small>}</div>
  </article>
}
