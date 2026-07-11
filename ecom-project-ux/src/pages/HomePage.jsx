import { Link, useNavigate } from 'react-router-dom'
import Navbar from '../components/Navbar'
import '../styles/pages/HomePage.css'

const CATEGORIES = [
  { name: 'Electronics', icon: '📱' },
  { name: 'Laptop',      icon: '💻' },
  { name: 'Fashion',     icon: '👗' },
  { name: 'Beauty',      icon: '💄' },
  { name: 'Grocery',     icon: '🛒' },
  { name: 'Home',        icon: '🏠' },
  { name: 'Sports',      icon: '⚽' },
  { name: 'Books',       icon: '📚' },
  { name: 'Toys',        icon: '🧸' },
]

function HomePage() {
  const navigate = useNavigate()

  function handleCategoryClick(categoryName) {
    navigate(`/products?category=${encodeURIComponent(categoryName)}`)
  }

  return (
    <>
      <Navbar />
      <section className="hero">
        <h1>Welcome to YKart</h1>
        <p>Your one-stop destination for amazing products at unbeatable prices</p>
        <Link to="/products" className="cta-button">Shop Now</Link>
      </section>

      <section className="categories-section">
        <h2 className="section-title">Shop by Category</h2>
        <div className="categories-grid">
          {CATEGORIES.map(cat => (
            <button
              key={cat.name}
              className="category-card"
              onClick={() => handleCategoryClick(cat.name)}
            >
              <div className="category-icon">{cat.icon}</div>
              <div className="category-name">{cat.name}</div>
            </button>
          ))}
        </div>
      </section>

      <footer className="footer">
        <p>&copy; 2026 YKart. All rights reserved.</p>
      </footer>
    </>
  )
}

export default HomePage
