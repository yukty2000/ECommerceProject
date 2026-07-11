import { Link, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import SearchBar from './SearchBar'
import '../styles/components/Navbar.css'

function Navbar() {
  const { pathname } = useLocation()
  const { user, logout, isAuthenticated, hasRole } = useAuth()
  const { getCartCount } = useCart()
  const cartCount = getCartCount()

  const handleLogout = () => {
    logout()
    window.location.href = '/'
  }

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-logo">YKart</Link>
      <div className="navbar-links">
        <Link to="/" className={pathname === '/' ? 'active' : ''}>Home</Link>
        <Link to="/products" className={pathname.startsWith('/products') ? 'active' : ''}>Products</Link>
        <SearchBar />
        
        {isAuthenticated() && hasRole('ROLE_ADMIN') && (
          <Link to="/add-product" className={pathname === '/add-product' ? 'active' : ''}>Add Product</Link>
        )}
        <Link to="/cart" className={`navbar-cart-icon${pathname === '/cart' ? ' active' : ''}`}>
          🛒
          {cartCount > 0 && <span className="cart-badge">{cartCount}</span>}
        </Link>
      </div>

      <div className="navbar-user">
        {isAuthenticated() ? (
          <>
            <span className="user-info">
              <strong>{user?.username}</strong>
              {hasRole('ROLE_ADMIN') && <span className="badge">Admin</span>}
            </span>
            <button className="btn-logout" onClick={handleLogout}>
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="nav-link">Login</Link>
            <Link to="/register" className="nav-link btn-register">Register</Link>
          </>
        )}
      </div>
    </nav>
  )
}

export default Navbar
