import axiosClient, { ApiResponse } from './axiosClient';
import type {
  Category,
  PageData,
  ProductDetail,
  ProductFilterParams,
  ProductSummary,
} from '../types/product';

export const productApi = {
  getCategories() {
    return axiosClient.get<ApiResponse<Category[]>>('/categories');
  },
  getProducts(params: ProductFilterParams) {
    return axiosClient.get<ApiResponse<PageData<ProductSummary>>>('/products', { params });
  },
  getById(id: number) {
    return axiosClient.get<ApiResponse<ProductDetail>>(`/products/${id}`);
  },
};

