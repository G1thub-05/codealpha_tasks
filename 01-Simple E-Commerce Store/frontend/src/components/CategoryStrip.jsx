import { Smartphone, Laptop, Headphones, Watch, House, Shirt, Sparkles, Volleyball, MoreHorizontal, Grid2X2, BookOpen } from 'lucide-react'
import '../styles/category-strip.css'

const categories = [
  { name: 'All Categories', label: 'All Categories', Icon: Grid2X2 },
  { name: 'Mobiles', label: 'Mobiles', Icon: Smartphone },
  { name: 'Laptops', label: 'Laptops', Icon: Laptop },
  { name: 'Audio', label: 'Audio', Icon: Headphones },
  { name: 'Wearables', label: 'Wearables', Icon: Watch },
  { name: 'Home & Kitchen', label: 'Home & Kitchen', Icon: House },
  { name: 'Fashion', label: 'Fashion', Icon: Shirt },
  { name: 'Beauty', label: 'Beauty', Icon: Sparkles },
  { name: 'Sports', label: 'Sports', Icon: Volleyball },
  { name: 'Books', label: 'Books', Icon: BookOpen },
  { name: 'More', label: 'More', Icon: MoreHorizontal },
]

export default function CategoryStrip({ active, onChange, categoryNames }) {
  const shown = categoryNames?.length ? categoryNames.map(name => ({ name, label:name, Icon:categories.find(item=>item.name===name)?.Icon||MoreHorizontal })) : categories
  return <div className="category-strip" aria-label="Shop by category">
    {shown.map(({ name, label, Icon }) => <button className={`category-tile ${active === name ? 'is-active' : ''}`} key={name} onClick={() => onChange(name === 'More' ? 'All Categories' : name)}>
      <span className="category-tile__icon"><Icon size={22} strokeWidth={1.7}/></span><span>{label}</span>
    </button>)}
  </div>
}
