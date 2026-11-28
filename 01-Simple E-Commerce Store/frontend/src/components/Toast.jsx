import { Check } from 'lucide-react'
import '../styles/toast.css'
export default function Toast({message}){return message?<div role="status" className="toast"><span><Check size={15}/></span>{message}</div>:null}
