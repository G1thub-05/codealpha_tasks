import { useEffect, useRef, useState } from 'react'
import { LockKeyhole, Video } from 'lucide-react'

const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID

export default function AuthPage({ onGoogleCredential }) {
  const buttonRef = useRef(null)
  const callbackRef = useRef(onGoogleCredential)
  callbackRef.current=onGoogleCredential
  const [error,setError]=useState(''),[busy,setBusy]=useState(false)
  useEffect(()=>{
    if(!GOOGLE_CLIENT_ID)return
    const renderButton=()=>{
      if(!window.google?.accounts?.id||!buttonRef.current)return
      window.google.accounts.id.initialize({client_id:GOOGLE_CLIENT_ID,callback:async({credential})=>{
        setBusy(true);setError('')
        try{await callbackRef.current(credential)}catch(ex){setError(ex.message||'Google sign-in failed. Please try again.')}finally{setBusy(false)}
      }})
      buttonRef.current.replaceChildren()
      window.google.accounts.id.renderButton(buttonRef.current,{theme:'outline',size:'large',shape:'rectangular',text:'continue_with',width:340,logo_alignment:'left'})
    }
    const script=document.querySelector('script[src*="accounts.google.com/gsi/client"]')
    if(window.google?.accounts?.id)renderButton()
    else if(script)script.addEventListener('load',renderButton,{once:true})
    return()=>script?.removeEventListener('load',renderButton)
  },[])
  return <main className="auth-screen"><div className="auth-orb auth-orb-one"/><div className="auth-orb auth-orb-two"/><a className="brand auth-brand" href="#home"><span className="brand-mark"><Video size={19} fill="currentColor"/></span><span>Aero<span className="brand-soft">Meet</span></span></a><section className="auth-card"><div className="auth-card-icon"><Video size={20}/></div><div className="auth-eyebrow">YOUR TEAM, IN THE ROOM</div><h1>Meet with your team</h1><p>Continue with your Google account. Your Gmail account works automatically; no separate AeroMeet account is needed.</p>{GOOGLE_CLIENT_ID?<div className={`google-button-wrap ${busy?'is-busy':''}`} ref={buttonRef}/>:<div className="google-setup-note"><b>Google sign-in needs setup</b><span>Add <code>VITE_GOOGLE_CLIENT_ID</code> to <code>frontend/.env.local</code>, then restart Vite.</span></div>}{error&&<div className="auth-error">{error}</div>}<div className="auth-divider"><span>SECURE GOOGLE SIGN-IN</span></div><div className="auth-assurance"><LockKeyhole size={13}/><span>We verify your Google identity and create your meeting profile automatically.</span></div></section><div className="auth-foot"><span><LockKeyhole size={12}/> Your meetings stay private</span><span>© 2026 AeroMeet, Inc.</span></div></main>
}
