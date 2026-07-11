import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Navbar from '../components/Navbar'
import '../styles/pages/AddProductPage.css'

function AddProductPage() {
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
  const [imagePreview, setImagePreview] = useState(null)
  const [error, setError] = useState(null)
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)

  const categories = ['Electronics', 'Laptop', 'Fashion', 'Beauty', 'Grocery', 'Home', 'Sports', 'Books', 'Toys']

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
    if (!imageFile) {
      setError('Product image is required')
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

    setLoading(true)

    try {
      // Create FormData for multipart submission
      const multipartData = new FormData()
      multipartData.append('name', formData.name.trim())
      multipartData.append('brand', formData.brand.trim())
      multipartData.append('category', formData.category.trim())
      multipartData.append('price', parseFloat(formData.price))
      multipartData.append('description', formData.description.trim())
      multipartData.append('quantity', parseInt(formData.quantity))
      multipartData.append('imageFile', imageFile)

      const response = await fetch('http://localhost:8080/api/products', {
        method: 'POST',
        body: multipartData
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(errorData.message || 'Failed to create product')
      }

      setSuccess(true)
      // Redirect to products page after 1.5 seconds
      setTimeout(() => {
        navigate('/products')
      }, 1500)
    } catch (err) {
      setError(err.message || 'An error occurred while creating the product')
      setLoading(false)
    }
  }

  return (
    <>
      <Navbar />
      <div className="add-product-container">
        <div className="add-product-form-wrapper">
          <h1>Add New Product</h1>

          {error && <div className="status-message error">{error}</div>}
          {success && (
            <div className="status-message success">
              ✓ Product created successfully! Redirecting...
            </div>
          )}

          <form onSubmit={handleSubmit} className="add-product-form">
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
                  disabled={loading}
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
                  disabled={loading}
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
                  disabled={loading}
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
                  disabled={loading}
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
                disabled={loading}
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
                  disabled={loading}
                />
              </div>

              <div className="form-group">
                <label htmlFor="imageFile">Product Image *</label>
                <input
                  type="file"
                  id="imageFile"
                  name="imageFile"
                  accept="image/*"
                  onChange={handleImageChange}
                  disabled={loading}
                />
                <span className="file-help-text">Max 5MB, JPG/PNG</span>
              </div>
            </div>

            {imagePreview && (
              <div className="image-preview-section">
                <label>Image Preview</label>
                <img src={imagePreview} alt="Preview" className="image-preview" />
              </div>
            )}

            <div className="form-actions">
              <button
                type="submit"
                className="btn btn-primary"
                disabled={loading}
              >
                {loading ? 'Creating Product...' : 'Add Product'}
              </button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => navigate('/products')}
                disabled={loading}
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      </div>
    </>
  )
}

export default AddProductPage
