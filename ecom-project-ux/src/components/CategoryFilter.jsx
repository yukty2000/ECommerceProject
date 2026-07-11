import '../styles/components/CategoryFilter.css'

const CATEGORIES = ['All', 'Electronics', 'Laptop', 'Fashion', 'Beauty', 'Grocery', 'Home', 'Sports', 'Books', 'Toys']

function CategoryFilter({ selectedCategory, onCategoryChange }) {
  return (
    <div className="category-filter-wrapper">
      <p className="filter-label">Filter by category</p>
      <div className="category-filter">
        {CATEGORIES.map(cat => (
          <button
            key={cat}
            className={`filter-pill${(selectedCategory === cat || (!selectedCategory && cat === 'All')) ? ' active' : ''}`}
            onClick={() => onCategoryChange(cat === 'All' ? null : cat)}
          >
            {cat}
          </button>
        ))}
      </div>
    </div>
  )
}

export default CategoryFilter
