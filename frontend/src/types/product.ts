export type ProductStatus = 'ACTIVE' | 'INACTIVE';
export type VariantStatus = 'ACTIVE' | 'INACTIVE' | 'OUT_OF_STOCK';

export interface Category {
  id: number;
  name: string;
  description?: string | null;
  parentId?: number | null;
  status: string;
}

export interface ProductVariant {
  id: number;
  color?: string | null;
  size?: string | null;
  stockQuantity: number;
  basePrice: number;
  salePrice?: number | null;
  status: VariantStatus;
}

export interface ProductSummary {
  id: number;
  name: string;
  sku: string;
  brand?: string | null;
  thumbnail?: string | null;
  minPrice: number;
  maxPrice: number;
  status: ProductStatus;
}

export interface ProductImage {
  id: number;
  imageUrl: string;
  isThumbnail: boolean;
  sortOrder: number;
}

export interface ProductDetail {
  id: number;
  name: string;
  sku: string;
  description?: string | null;
  brand?: string | null;
  gender?: string | null;
  frameMaterial?: string | null;
  shape?: string | null;
  status: ProductStatus;
  category: Category;
  images: ProductImage[];
  variants: ProductVariant[];
}

export interface PageData<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface ProductFilterParams {
  page?: number;
  size?: number;
  keyword?: string;
  categoryId?: number;
  color?: string;
  sizeName?: string;
  gender?: 'MEN' | 'WOMEN' | 'UNISEX';
  frameMaterial?: string;
  shape?: string;
  minPrice?: number;
  maxPrice?: number;
  sortBy?: 'createdAt' | 'name' | 'price';
  sortDir?: 'asc' | 'desc';
}

