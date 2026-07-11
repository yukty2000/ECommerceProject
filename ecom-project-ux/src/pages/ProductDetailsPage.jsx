import { useEffect, useState } from 'react'
import { useParams, Link, useNavigate } from 'react-router-dom'
import Navbar from '../components/Navbar'
import { useCart } from '../context/CartContext'
import { useAuth } from '../context/AuthContext'
import '../styles/pages/ProductDetailsPage.css'

function ProductDetailsPage() {
  const { productId } = useParams()
  const navigate = useNavigate()
  const { addToCart } = useCart()
  const { hasRole } = useAuth()
  const [product, setProduct] = useState(null)
  const [imageUrl, setImageUrl] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [showSuccess, setShowSuccess] = useState(false)
  const [showDeleteDialog, setShowDeleteDialog] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [imageError, setImageError] = useState(false)

  useEffect(() => {
    // Fetch product data from API
    fetch(`http://localhost:8080/api/products/${productId}`)
      .then(res => {
        if (!res.ok) throw new Error('Product not found')
        return res.json()
      })
      .then(data => {
        setProduct(data)
        setLoading(false)
      })
      .catch(err => {
        setError(err.message)
        setLoading(false)
      })

    // Fetch product image separately from the image endpoint
    fetch(`http://localhost:8080/api/products/${productId}/image`)
      .then(res => {
        if (!res.ok) {
          console.warn(`Image not found for product ${productId}`)
          setImageError(true)
          return null
        }
        return res.blob()
      })
      .then(blob => {
        if (blob) {
          const url = URL.createObjectURL(blob)
          setImageUrl(url)
          setImageError(false)
        }
      })
      .catch(err => {
        console.error(`Error fetching image for product ${productId}:`, err)
        setImageError(true)
      })
  }, [productId])

  async function handleAddToCart() {
    const result = await addToCart(product)
    if (result?.success === false) {
      setError(result.message)
      setTimeout(() => setError(null), 4000)
    } else {
      setShowSuccess(true)
      setTimeout(() => setShowSuccess(false), 3000)
    }
  }

  function handleUpdateProduct() {
    navigate(`/products/${productId}/edit`)
  }

  function handleDeleteClick() {
    setShowDeleteDialog(true)
  }

  function handleCancelDelete() {
    setShowDeleteDialog(false)
  }

  async function handleConfirmDelete() {
    setDeleting(true)
    try {
      const response = await fetch(`http://localhost:8080/api/products/${productId}`, {
        method: 'DELETE'
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(errorData.message || 'Failed to delete product')
      }

      setShowDeleteDialog(false)
      // Redirect to products page after successful deletion
      setTimeout(() => {
        navigate('/products')
      }, 1000)
    } catch (err) {
      setError(err.message || 'Failed to delete product')
      setDeleting(false)
      setShowDeleteDialog(false)
    }
  }

  function formatDate(dateValue) {
    if (!dateValue) return 'N/A'
    return new Date(dateValue).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    })
  }

  return (
    <>
      <Navbar />
      <div className="breadcrumb">
        <Link to="/">Home</Link> / <Link to="/products">Products</Link> /
        <span> {product?.name ?? '...'}</span>
      </div>
      <div className="product-details-container">
        {loading && <div className="status-message">Loading product...</div>}
        {error && <div className="status-message error">Error: {error}</div>}
        {!loading && !error && product && (
          <div className="product-details">
            <div className="product-image-section">
              <div className="product-main-image">
                {imageUrl ? (
                  <img src={imageUrl} alt={product.name} onError={() => setImageError(true)} />
                ) : (
                  <div className="image-placeholder">
                    <span>📦</span>
                    <p>No image available</p>
                  </div>
                )}
              </div>
            </div>
            <div className="product-info-section">
              <div className="product-category">{product.category}</div>
              <h1 className="product-name">{product.name}</h1>
              <div className="price-section">
                <div className="current-price">${product.price?.toFixed(2)}</div>
              </div>
              <div className="description-section">
                <div className="description-title">Description</div>
                <div className="description-text">{product.description}</div>
              </div>
              <div className="specifications">
                <div className="spec-item">
                  <span className="spec-label">Brand:</span>
                  <span className="spec-value">{product.brand}</span>
                </div>
                <div className="spec-item">
                  <span className="spec-label">Available Quantity:</span>
                  <span className="spec-value">{product.quantity} units</span>
                </div>
                <div className="spec-item">
                  <span className="spec-label">Release Date:</span>
                  <span className="spec-value">{formatDate(product.releaseDate)}</span>
                </div>
              </div>
              <div className="action-section">
                <button className="add-to-cart-btn" onClick={handleAddToCart}>
                  Add to Cart
                </button>
              </div>
              {hasRole('ROLE_ADMIN') && (
                <div className="edit-delete-section">
                  <button className="update-btn" onClick={handleUpdateProduct}>
                    Update Product
                  </button>
                  <button className="delete-btn" onClick={handleDeleteClick}>
                    Delete Product
                  </button>
                </div>
              )}
              {showSuccess && (
                <div className="success-message">
                  ✓ Product added to cart successfully!
                </div>
              )}
            </div>
          </div>
        )}
      </div>

      {/* Delete Confirmation Dialog */}
      {showDeleteDialog && (
        <div className="delete-dialog-overlay">
          <div className="delete-dialog">
            <div className="delete-dialog-title">Delete Product</div>
            <div className="delete-dialog-message">
              Are you sure you want to delete this product? This action cannot be undone.
            </div>
            <div className="delete-dialog-actions">
              <button 
                className="dialog-btn dialog-cancel-btn" 
                onClick={handleCancelDelete}
                disabled={deleting}
              >
                Cancel
              </button>
              <button 
                className="dialog-btn dialog-confirm-btn" 
                onClick={handleConfirmDelete}
                disabled={deleting}
              >
                {deleting ? 'Deleting...' : 'Delete'}
              </button>
            </div>
          </div>
        </div>
      )}

      <footer className="footer">
        <p>&copy; 2026 YKart. All rights reserved.</p>
      </footer>
    </>
  )
}

export default ProductDetailsPage
