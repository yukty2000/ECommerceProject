import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import Navbar from '../components/Navbar'
import ProductCard from '../components/ProductCard'
import CategoryFilter from '../components/CategoryFilter'
import '../styles/pages/ProductsListingPage.css'

function ProductsListingPage() {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [searchParams, setSearchParams] = useSearchParams()

  const selectedCategory = searchParams.get('category') || null

  useEffect(() => {
    fetch('http://localhost:8080/api/products')
      .then(res => {
        if (!res.ok) throw new Error('Failed to fetch products')
        return res.json()
      })
      .then(data => {
        setProducts(data)
        setLoading(false)
      })
      .catch(err => {
        setError(err.message)
        setLoading(false)
      })
  }, [])

  function handleCategoryChange(category) {
    if (category) {
      setSearchParams({ category })
    } else {
      setSearchParams({})
    }
  }

  const filteredProducts = selectedCategory
    ? products.filter(p => p.category === selectedCategory)
    : products

  return (
    <>
      <Navbar />
      <section className="page-header">
        <h1>{selectedCategory ? selectedCategory : 'All Products'}</h1>
        <p>Browse our complete collection of quality products</p>
      </section>
      <div className="products-container">
        <CategoryFilter
          selectedCategory={selectedCategory}
          onCategoryChange={handleCategoryChange}
        />
        {loading && <div className="status-message">Loading products...</div>}
        {error && <div className="status-message error">Error: {error}</div>}
        {!loading && !error && filteredProducts.length === 0 && (
          <div className="status-message">No products found in this category.</div>
        )}
        {!loading && !error && filteredProducts.length > 0 && (
          <div className="products-grid">
            {filteredProducts.map(product => (
              <ProductCard
                key={product.id}
                productId={product.id}
                name={product.name}
                category={product.category}
                description={product.description}
                price={product.price}
              />
            ))}
          </div>
        )}
      </div>
      <footer className="footer">
        <p>&copy; 2026 YKart. All rights reserved.</p>
      </footer>
    </>
  )
}

export default ProductsListingPage
