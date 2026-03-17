import { useEffect, useState } from 'react';
import { productApi } from '../api/productApi';
import Pagination from '../components/common/Pagination';
import ProductCard from '../components/product/ProductCard';
import ProductFilter from '../components/product/ProductFilter';
import type { PageData, ProductSummary } from '../types/product';

export default function ProductListPage() {
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState<{ keyword?: string; minPrice?: number; maxPrice?: number }>({});
  const [data, setData] = useState<PageData<ProductSummary>>({
    content: [],
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true,
  });

  useEffect(() => {
    async function fetchProducts() {
      const response = await productApi.getProducts({ page, size: 8, ...filters });
      setData(response.data.data);
    }

    void fetchProducts();
  }, [filters, page]);

  return (
    <div>
      <ProductFilter
        onApply={(values) => {
          setPage(0);
          setFilters(values);
        }}
      />
      <div style={{ display: 'grid', gap: 12, gridTemplateColumns: 'repeat(auto-fill, minmax(230px, 1fr))' }}>
        {data.content.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </div>
      <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
    </div>
  );
}
