import { createContext, useContext, useState, useEffect, useCallback } from 'react'
import { useAuth } from './AuthContext'

const CartContext = createContext()
const STORAGE_KEY = 'ykart_guest_cart'
const API_BASE = 'http://localhost:8080'

export function CartProvider({ children }) {
  const [cart, setCart] = useState([])
  const [loading, setLoading] = useState(false)
  const { isAuthenticated, token } = useAuth()

  // --- helpers ---
  function authHeaders() {
    return { 'Authorization': `Bearer ${token}`, 'Content-Type': 'application/json' }
  }

  function saveGuestCart(items) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(items))
  }

  function loadGuestCart() {
    try { return JSON.parse(localStorage.getItem(STORAGE_KEY)) || [] }
    catch { return [] }
  }

  // --- sync with backend on login / logout ---
  const fetchServerCart = useCallback(async () => {
    if (!isAuthenticated()) return
    setLoading(true)
    try {
      // merge any pending guest cart items first
      const guest = loadGuestCart()
      for (const item of guest) {
        await fetch(`${API_BASE}/api/cart/add`, {
          method: 'POST',
          headers: authHeaders(),
          body: JSON.stringify({ productId: item.productId, quantity: item.cartQuantity })
        })
      }
      localStorage.removeItem(STORAGE_KEY)

      const res = await fetch(`${API_BASE}/api/cart`, { headers: authHeaders() })
      if (res.ok) {
        const data = await res.json()
        setCart(data.map(serverItemToLocal))
      }
    } catch (e) {
      console.error('Cart sync error', e)
    } finally {
      setLoading(false)
    }
  }, [isAuthenticated, token])

  useEffect(() => {
    if (token) {
      fetchServerCart()
    } else {
      setCart(loadGuestCart())
    }
  }, [token])

  function serverItemToLocal(item) {
    return {
      cartItemId: item.cartItemId,
      productId: item.productId,
      id: item.productId,
      name: item.productName,
      category: item.category,
      price: item.price,
      cartQuantity: item.quantity,
      subtotal: item.subtotal,
      available: item.available
    }
  }

  // --- public actions ---
  async function addToCart(product, qty = 1) {
    if (isAuthenticated()) {
      try {
        const res = await fetch(`${API_BASE}/api/cart/add`, {
          method: 'POST',
          headers: authHeaders(),
          body: JSON.stringify({ productId: product.id, quantity: qty })
        })
        if (res.ok) {
          const updated = await res.json()
          setCart(prev => {
            const exists = prev.find(i => i.productId === updated.productId)
            if (exists) return prev.map(i => i.productId === updated.productId ? serverItemToLocal(updated) : i)
            return [...prev, serverItemToLocal(updated)]
          })
          return { success: true }
        } else {
          const errData = await res.json().catch(() => ({}))
          const message = errData.message || 'Could not add to cart'
          return { success: false, message }
        }
      } catch (e) {
        console.error('addToCart error', e)
        return { success: false, message: 'Network error' }
      }
    } else {
      setCart(prev => {
        const exists = prev.find(i => i.id === product.id)
        let next
        if (exists) {
          next = prev.map(i => i.id === product.id ? { ...i, cartQuantity: i.cartQuantity + qty } : i)
        } else {
          next = [...prev, { ...product, productId: product.id, cartQuantity: qty }]
        }
        saveGuestCart(next)
        return next
      })
      return { success: true }
    }
  }

  async function updateQuantity(productId, quantity) {
    if (quantity < 1) return removeFromCart(productId)
    if (isAuthenticated()) {
      try {
        const res = await fetch(`${API_BASE}/api/cart/${productId}`, {
          method: 'PUT',
          headers: authHeaders(),
          body: JSON.stringify({ quantity })
        })
        if (res.ok) {
          const updated = await res.json()
          setCart(prev => prev.map(i => i.productId === productId ? serverItemToLocal(updated) : i))
        }
      } catch (e) { console.error('updateQuantity error', e) }
    } else {
      setCart(prev => {
        const next = prev.map(i => i.id === productId ? { ...i, cartQuantity: quantity } : i)
        saveGuestCart(next)
        return next
      })
    }
  }

  async function removeFromCart(productId) {
    if (isAuthenticated()) {
      try {
        await fetch(`${API_BASE}/api/cart/${productId}`, {
          method: 'DELETE',
          headers: authHeaders()
        })
      } catch (e) { console.error('removeFromCart error', e) }
    }
    setCart(prev => {
      const next = prev.filter(i => (i.productId ?? i.id) !== productId)
      if (!isAuthenticated()) saveGuestCart(next)
      return next
    })
  }

  async function clearCart() {
    if (isAuthenticated()) {
      try {
        await fetch(`${API_BASE}/api/cart`, { method: 'DELETE', headers: authHeaders() })
      } catch (e) { console.error('clearCart error', e) }
    } else {
      localStorage.removeItem(STORAGE_KEY)
    }
    setCart([])
  }

  function getCartCount() {
    return cart.reduce((sum, i) => sum + i.cartQuantity, 0)
  }

  function getTotalPrice() {
    return cart.reduce((sum, i) => sum + Number(i.price) * i.cartQuantity, 0)
  }

  return (
    <CartContext.Provider value={{ cart, loading, addToCart, updateQuantity, removeFromCart, clearCart, getCartCount, getTotalPrice }}>
      {children}
    </CartContext.Provider>
  )
}

export function useCart() {
  return useContext(CartContext)
}
