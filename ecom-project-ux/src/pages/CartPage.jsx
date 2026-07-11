import { useNavigate, Link } from 'react-router-dom'
import Navbar from '../components/Navbar'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import '../styles/pages/CartPage.css'

function CartPage() {
  const { cart, loading, updateQuantity, removeFromCart, clearCart, getTotalPrice } = useCart()
  const { isAuthenticated } = useAuth()
  const navigate = useNavigate()

  if (!isAuthenticated()) {
    return (
      <>
        <Navbar />
        <div className="cart-empty-state">
          <div className="cart-empty-icon">🛒</div>
          <h2>Please log in to view your cart</h2>
          <p>Your cart is saved when you're logged in.</p>
          <Link to="/login" className="cart-btn cart-btn-primary">Log In</Link>
        </div>
      </>
    )
  }

  if (loading) {
    return (
      <>
        <Navbar />
        <div className="cart-empty-state"><p>Loading cart...</p></div>
      </>
    )
  }

  const total = getTotalPrice()
  const TAX_RATE = 0.08
  const tax = total * TAX_RATE
  const grandTotal = total + tax

  return (
    <>
      <Navbar />
      <div className="cart-page">
        <div className="cart-header">
          <Link to="/products" className="cart-back-link">← Continue Shopping</Link>
          <h1 className="cart-title">Shopping Cart</h1>
          {cart.length > 0 && (
            <button className="cart-btn cart-btn-clear" onClick={clearCart}>
              Clear Cart
            </button>
          )}
        </div>

        {cart.length === 0 ? (
          <div className="cart-empty-state">
            <div className="cart-empty-icon">🛒</div>
            <h2>Your cart is empty</h2>
            <p>Browse our products and add something you like!</p>
            <Link to="/products" className="cart-btn cart-btn-primary">Browse Products</Link>
          </div>
        ) : (
          <div className="cart-layout">
            {/* Cart Items */}
            <div className="cart-items">
              {cart.map(item => (
                <div key={item.productId ?? item.id} className="cart-item">
                  <div className="cart-item-image">
                    <img
                      src={`http://localhost:8080/api/products/${item.productId ?? item.id}/image`}
                      alt={item.name}
                      onError={e => { e.target.style.display = 'none'; e.target.nextSibling.style.display = 'flex' }}
                    />
                    <div className="cart-img-fallback" style={{ display: 'none' }}>📦</div>
                  </div>
                  <div className="cart-item-info">
                    <Link to={`/products/${item.productId ?? item.id}`} className="cart-item-name">
                      {item.name}
                    </Link>
                    <div className="cart-item-category">{item.category}</div>
                    <div className="cart-item-price">${Number(item.price).toFixed(2)}</div>
                    {!item.available && (
                      <div className="cart-item-unavailable">⚠ Currently unavailable</div>
                    )}
                  </div>
                  <div className="cart-item-controls">
                    <div className="cart-quantity-selector">
                      <button
                        className="qty-btn"
                        onClick={() => updateQuantity(item.productId ?? item.id, item.cartQuantity - 1)}
                      >−</button>
                      <span className="qty-value">{item.cartQuantity}</span>
                      <button
                        className="qty-btn"
                        onClick={() => updateQuantity(item.productId ?? item.id, item.cartQuantity + 1)}
                      >+</button>
                    </div>
                    <div className="cart-item-subtotal">
                      ${(Number(item.price) * item.cartQuantity).toFixed(2)}
                    </div>
                    <button
                      className="cart-remove-btn"
                      onClick={() => removeFromCart(item.productId ?? item.id)}
                      title="Remove item"
                    >✕</button>
                  </div>
                </div>
              ))}
            </div>

            {/* Order Summary */}
            <div className="cart-summary">
              <h2 className="cart-summary-title">Order Summary</h2>
              <div className="cart-summary-row">
                <span>Subtotal</span>
                <span>${total.toFixed(2)}</span>
              </div>
              <div className="cart-summary-row">
                <span>Tax (8%)</span>
                <span>${tax.toFixed(2)}</span>
              </div>
              <div className="cart-summary-row">
                <span>Shipping</span>
                <span className="cart-free-shipping">Free</span>
              </div>
              <div className="cart-summary-divider" />
              <div className="cart-summary-row cart-summary-total">
                <span>Total</span>
                <span>${grandTotal.toFixed(2)}</span>
              </div>
              <button
                className="cart-btn cart-btn-primary cart-checkout-btn"
                onClick={() => alert('Checkout coming soon!')}
              >
                Proceed to Checkout
              </button>
            </div>
          </div>
        )}
      </div>

      <footer className="footer">
        <p>&copy; 2026 YKart. All rights reserved.</p>
      </footer>
    </>
  )
}

export default CartPage
