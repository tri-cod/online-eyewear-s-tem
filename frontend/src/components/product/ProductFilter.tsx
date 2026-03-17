import { useState } from 'react';

interface ProductFilterProps {
  onApply: (values: { keyword?: string; minPrice?: number; maxPrice?: number }) => void;
}

export default function ProductFilter({ onApply }: ProductFilterProps) {
  const [keyword, setKeyword] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');

  return (
    <div className="card" style={{ marginBottom: 16 }}>
      <h3>Filter products</h3>
      <div style={{ display: 'grid', gap: 8, gridTemplateColumns: '1fr 1fr 1fr auto' }}>
        <input
          className="input"
          placeholder="Keyword"
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <input
          className="input"
          placeholder="Min price"
          type="number"
          value={minPrice}
          onChange={(e) => setMinPrice(e.target.value)}
        />
        <input
          className="input"
          placeholder="Max price"
          type="number"
          value={maxPrice}
          onChange={(e) => setMaxPrice(e.target.value)}
        />
        <button
          className="btn btn-primary"
          onClick={() =>
            onApply({
              keyword: keyword || undefined,
              minPrice: minPrice ? Number(minPrice) : undefined,
              maxPrice: maxPrice ? Number(maxPrice) : undefined,
            })
          }
        >
          Apply
        </button>
      </div>
    </div>
  );
}

