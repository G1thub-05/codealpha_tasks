import './Avatar.css';

const palettes = [['#eeeaff','#6857c9'],['#ffecdf','#c77a4e'],['#def2e9','#398a68'],['#fde5e8','#bd6176'],['#e2effb','#4f7fae'],['#f8efcf','#a58834']];

export default function Avatar({ name = '?', seed = 0, className = '' }) {
  const [background, color] = palettes[Math.abs(Number(seed) || 0) % palettes.length];
  const safeName = typeof name === 'string' ? name : '';
  const initials = safeName.trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase();
  return <div className={`avatar ${className}`} style={{ background, color }}>{initials || '?'}</div>;
}
