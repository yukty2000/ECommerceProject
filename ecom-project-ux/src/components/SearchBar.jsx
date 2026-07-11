import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import '../styles/components/SearchBar.css'

function SearchBar() {
  const [searchQuery, setSearchQuery] = useState('')
  const [searchResults, setSearchResults] = useState([])
  const [showDropdown, setShowDropdown] = useState(false)
  const [isLoading, setIsLoading] = useState(false)
  const navigate = useNavigate()

  const handleSearch = async () => {
    if (!searchQuery.trim()) {
      setShowDropdown(false)
      return
    }

    setIsLoading(true)
    try {
      const response = await fetch(`http://localhost:8080/api/products/search?q=${encodeURIComponent(searchQuery)}`)
      const data = await response.json()
      setSearchResults(data)
      setShowDropdown(true)
    } catch (error) {
      console.error('Search failed:', error)
      setSearchResults([])
      setShowDropdown(true)
    } finally {
      setIsLoading(false)
    }
  }

  const handleKeyPress = (e) => {
    if (e.key === 'Enter') {
      handleSearch()
    }
  }

  const handleResultClick = (productId) => {
    navigate(`/products/${productId}`)
    setSearchQuery('')
    setShowDropdown(false)
    setSearchResults([])
  }

  const handleClickOutside = (e) => {
    if (e.target.closest('.search-container')) return
    setShowDropdown(false)
  }

  return (
    <div className="search-container" onClick={(e) => e.stopPropagation()}>
      <input
        type="text"
        className="search-input"
        placeholder="Search products..."
        value={searchQuery}
        onChange={(e) => setSearchQuery(e.target.value)}
        onKeyPress={handleKeyPress}
        onFocus={() => searchQuery && searchResults.length > 0 && setShowDropdown(true)}
      />
      <button
        className="search-button"
        onClick={handleSearch}
        disabled={!searchQuery.trim()}
      >
        Go
      </button>
      
      {showDropdown && (
        <div className={`search-dropdown ${showDropdown ? 'open' : ''}`}>
          {isLoading ? (
            <div className="search-empty-state">Loading...</div>
          ) : searchResults.length > 0 ? (
            searchResults.map((result) => (
              <button
                key={result.id}
                className="search-result-item"
                onClick={() => handleResultClick(result.id)}
              >
                {result.name}
              </button>
            ))
          ) : (
            <div className="search-empty-state">No results available</div>
          )}
        </div>
      )}
    </div>
  )
}

export default SearchBar
