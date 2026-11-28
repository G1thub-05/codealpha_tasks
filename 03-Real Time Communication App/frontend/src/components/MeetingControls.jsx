import { useState } from 'react'
import { Captions, Hand, Maximize2, Mic, MicOff, MonitorUp, MoreHorizontal, PenLine, PhoneOff, Settings2, Smile, Video, VideoOff, X } from 'lucide-react'

const reactions = ['👍', '❤️', '😂', '👏', '🎉', '😮']

export default function MeetingControls({ mic, camera, setMic, setCamera, onLeave, onShare, onBoard, onSettings, onDetails, onFullscreen, handRaised, onRaiseHand, fullscreen }) {
  const [reactionOpen, setReactionOpen] = useState(false)
  const [moreOpen, setMoreOpen] = useState(false)
  const closeMenus = () => { setReactionOpen(false); setMoreOpen(false) }

  return <div className="meeting-controls">
    <div className="control-cluster">
      <button className={`control-button ${!mic ? 'control-off' : ''}`} onClick={() => setMic(!mic)} aria-label={mic ? 'Mute microphone' : 'Unmute microphone'} aria-pressed={mic}>
        {mic ? <Mic size={19}/> : <MicOff size={19}/>}<span>{mic ? 'Mute' : 'Unmute'}</span>
      </button>
      <button className={`control-button ${!camera ? 'control-off' : ''}`} onClick={() => setCamera(!camera)} aria-label={camera ? 'Stop video' : 'Start video'} aria-pressed={camera}>
        {camera ? <Video size={19}/> : <VideoOff size={19}/>}<span>{camera ? 'Stop video' : 'Start video'}</span>
      </button>
      <button className="control-button" onClick={onShare} aria-label="Share screen"><MonitorUp size={19}/><span>Share screen</span></button>
    </div>
    <div className="control-cluster secondary-controls">
      <button className={`icon-control ${handRaised?'is-active':''}`} onClick={onRaiseHand} title={handRaised?'Lower hand':'Raise hand'} aria-label={handRaised?'Lower hand':'Raise hand'} aria-pressed={handRaised}><Hand size={19}/></button>
      <div className="control-menu-anchor">
        <button className={`icon-control ${reactionOpen?'is-active':''}`} onClick={()=>{setReactionOpen(open=>!open);setMoreOpen(false)}} title="Reactions" aria-label="Open reactions" aria-expanded={reactionOpen}><Smile size={19}/></button>
        {reactionOpen&&<div className="control-popover reaction-popover" role="menu" aria-label="Choose a reaction">{reactions.map(emoji=><button key={emoji} role="menuitem" onClick={()=>{onReact(emoji);setReactionOpen(false)}}>{emoji}</button>)}</div>}
      </div>
      <button className="icon-control" onClick={onBoard} title="Open whiteboard" aria-label="Open whiteboard"><PenLine size={19}/></button>
      <button className="icon-control" onClick={onSettings} title="Meeting settings" aria-label="Meeting settings"><Settings2 size={19}/></button>
      <div className="control-menu-anchor more-control">
        <button className={`icon-control ${moreOpen?'is-active':''}`} onClick={()=>{setMoreOpen(open=>!open);setReactionOpen(false)}} title="More meeting options" aria-label="More meeting options" aria-expanded={moreOpen}>{moreOpen?<X size={19}/>:<MoreHorizontal size={21}/>}</button>
        {moreOpen&&<div className="control-popover more-popover" role="menu" aria-label="More meeting options">
          <button role="menuitem" onClick={()=>{closeMenus();onDetails()}}><Captions size={15}/> Meeting details</button>
          <button role="menuitem" onClick={()=>{closeMenus();onFullscreen()}}>{fullscreen?<X size={15}/>:<Maximize2 size={15}/>} {fullscreen?'Exit fullscreen':'Enter fullscreen'}</button>
          <button role="menuitem" onClick={()=>{closeMenus();onBoard()}}><PenLine size={15}/> Whiteboard</button>
        </div>}
      </div>
    </div>
    <button className="leave-button" onClick={onLeave} aria-label="Leave meeting"><PhoneOff size={19}/><span>Leave</span></button>
  </div>
}
