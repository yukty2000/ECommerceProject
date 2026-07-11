import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import '../styles/components/ProductCard.css'

function ProductCard({ productId, name, category, description, price }) {
  const navigate = useNavigate()
  const [imageUrl, setImageUrl] = useState(null)
  const [loadingImage, setLoadingImage] = useState(true)
  const [imageError, setImageError] = useState(false)

  useEffect(() => {
    // Fetch image separately from the product image endpoint
    fetch(`http://localhost:8080/api/products/${productId}/image`)
      .then(res => {
        if (!res.ok) {
          console.warn(`Image not found for product ${productId}`)
          setImageError(true)
          setLoadingImage(false)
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
        setLoadingImage(false)
      })
      .catch(err => {
        console.error(`Error fetching image for product ${productId}:`, err)
        setImageError(true)
        setLoadingImage(false)
      })
  }, [productId])

  return (
    <div className="product-card" onClick={() => navigate(`/products/${productId}`)}>
      <div className="product-image">
        {loadingImage ? (
          <span className="loading">⏳</span>
        ) : imageUrl ? (
          <img src={imageUrl} alt={name} loading="lazy" onError={() => setImageError(true)} />
        ) : (
          <span className="placeholder">📦</span>
        )}
      </div>
      <div className="product-info">
        <div className="product-category">{category}</div>
        <div className="product-name">{name}</div>
        <div className="product-description">{description}</div>
        <div className="product-price">${price?.toFixed(2)}</div>
      </div>
    </div>
  )
}

export default ProductCard
