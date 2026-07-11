import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import Navbar from '../components/Navbar'
import '../styles/pages/EditProductPage.css'

function EditProductPage() {
  const { productId } = useParams()
  const navigate = useNavigate()
  const [formData, setFormData] = useState({
    name: '',
    brand: '',
    category: '',
    price: '',
    description: '',
    quantity: ''
  })
  const [imageFile, setImageFile] = useState(null)
  const [currentImageUrl, setCurrentImageUrl] = useState(null)
  const [imagePreview, setImagePreview] = useState(null)
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [success, setSuccess] = useState(false)

  const categories = ['Electronics', 'Laptop', 'Fashion', 'Beauty', 'Grocery', 'Home', 'Sports', 'Books', 'Toys']

  // Fetch product data on mount
  useEffect(() => {
    async function fetchProduct() {
      try {
        const response = await fetch(`http://localhost:8080/api/products/${productId}`)
        if (!response.ok) throw new Error('Product not found')
        const product = await response.json()
        
        setFormData({
          name: product.name || '',
          brand: product.brand || '',
          category: product.category || '',
          price: product.price || '',
          description: product.description || '',
          quantity: product.quantity || ''
        })

        // Set current image URL
        setCurrentImageUrl(`http://localhost:8080/api/products/${productId}/image`)
        setLoading(false)
      } catch (err) {
        setError(err.message || 'Failed to load product')
        setLoading(false)
      }
    }

    fetchProduct()
  }, [productId])

  function handleInputChange(e) {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: value
    }))
    setError(null)
  }

  function handleImageChange(e) {
    const file = e.target.files[0]
    if (file) {
      // Validate file type
      if (!file.type.startsWith('image/')) {
        setError('Only image files are allowed')
        return
      }

      // Validate file size (5MB)
      const maxFileSize = 5 * 1024 * 1024
      if (file.size > maxFileSize) {
        setError('File size exceeds 5MB limit')
        return
      }

      setImageFile(file)
      setError(null)

      // Create image preview
      const reader = new FileReader()
      reader.onload = (event) => {
        setImagePreview(event.target.result)
      }
      reader.readAsDataURL(file)
    }
  }

  function validateForm() {
    if (!formData.name.trim()) {
      setError('Product name is required')
      return false
    }
    if (!formData.brand.trim()) {
      setError('Brand is required')
      return false
    }
    if (!formData.category.trim()) {
      setError('Category is required')
      return false
    }
    if (!formData.price || parseFloat(formData.price) <= 0) {
      setError('Price must be greater than 0')
      return false
    }
    if (!formData.description.trim()) {
      setError('Description is required')
      return false
    }
    if (!formData.quantity || parseInt(formData.quantity) < 0) {
      setError('Quantity must be 0 or greater')
      return false
    }
    return true
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError(null)
    setSuccess(false)

    // Validate form
    if (!validateForm()) {
      return
    }

    setSubmitting(true)

    try {
      // Create FormData for multipart submission
      const multipartData = new FormData()
      multipartData.append('name', formData.name.trim())
      multipartData.append('brand', formData.brand.trim())
      multipartData.append('category', formData.category.trim())
      multipartData.append('price', parseFloat(formData.price))
      multipartData.append('description', formData.description.trim())
      multipartData.append('quantity', parseInt(formData.quantity))
      
      // Only append image if a new one was selected
      if (imageFile) {
        multipartData.append('imageFile', imageFile)
      }

      const response = await fetch(`http://localhost:8080/api/products/${productId}`, {
        method: 'PUT',
        body: multipartData
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(errorData.message || 'Failed to update product')
      }

      setSuccess(true)
      // Redirect to product details page after 1.5 seconds
      setTimeout(() => {
        navigate(`/products/${productId}`)
      }, 1500)
    } catch (err) {
      setError(err.message || 'An error occurred while updating the product')
      setSubmitting(false)
    }
  }

  if (loading) {
    return (
      <>
        <Navbar />
        <div className="edit-product-container">
          <div className="status-message">Loading product...</div>
        </div>
      </>
    )
  }

  return (
    <>
      <Navbar />
      <div className="edit-product-container">
        <div className="edit-product-form-wrapper">
          <h1>Edit Product</h1>

          {error && <div className="status-message error">{error}</div>}
          {success && (
            <div className="status-message success">
              ✓ Product updated successfully! Redirecting...
            </div>
          )}

          <form onSubmit={handleSubmit} className="edit-product-form">
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="name">Product Name *</label>
                <input
                  type="text"
                  id="name"
                  name="name"
                  value={formData.name}
                  onChange={handleInputChange}
                  placeholder="e.g., Dell Inspiron 15"
                  disabled={submitting}
                />
              </div>

              <div className="form-group">
                <label htmlFor="brand">Brand *</label>
                <input
                  type="text"
                  id="brand"
                  name="brand"
                  value={formData.brand}
                  onChange={handleInputChange}
                  placeholder="e.g., Dell"
                  disabled={submitting}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="category">Category *</label>
                <select
                  id="category"
                  name="category"
                  value={formData.category}
                  onChange={handleInputChange}
                  disabled={submitting}
                >
                  <option value="">Select a category</option>
                  {categories.map(cat => (
                    <option key={cat} value={cat}>{cat}</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="price">Price ($) *</label>
                <input
                  type="number"
                  id="price"
                  name="price"
                  value={formData.price}
                  onChange={handleInputChange}
                  placeholder="99.99"
                  step="0.01"
                  min="0"
                  disabled={submitting}
                />
              </div>
            </div>

            <div className="form-group full-width">
              <label htmlFor="description">Description *</label>
              <textarea
                id="description"
                name="description"
                value={formData.description}
                onChange={handleInputChange}
                placeholder="Describe the product..."
                rows="4"
                disabled={submitting}
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="quantity">Quantity *</label>
                <input
                  type="number"
                  id="quantity"
                  name="quantity"
                  value={formData.quantity}
                  onChange={handleInputChange}
                  placeholder="10"
                  min="0"
                  disabled={submitting}
                />
              </div>

              <div className="form-group">
                <label htmlFor="imageFile">Product Image (Optional - leave blank to keep current)</label>
                <input
                  type="file"
                  id="imageFile"
                  name="imageFile"
                  accept="image/*"
                  onChange={handleImageChange}
                  disabled={submitting}
                />
                <span className="file-help-text">Max 5MB, JPG/PNG</span>
              </div>
            </div>

            {currentImageUrl && (
              <div className="image-preview-section">
                <label>Current Product Image</label>
                <img src={currentImageUrl} alt="Current" className="image-preview" />
              </div>
            )}

            {imagePreview && (
              <div className="image-preview-section">
                <label>New Image Preview</label>
                <img src={imagePreview} alt="Preview" className="image-preview" />
              </div>
            )}

            <div className="form-actions">
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => navigate(`/products/${productId}`)}
                disabled={submitting}
              >
                Cancel
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={submitting}
              >
                {submitting ? 'Updating Product...' : 'Update Product'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </>
  )
}

export default EditProductPage
