import axiosClient, { ApiResponse } from './axiosClient';
import type { AddCartItemRequest, Cart, UpdateCartItemRequest } from '../types/cart';

export const cartApi = {
  getMyCart() {
    return axiosClient.get<ApiResponse<Cart>>('/cart');
  },
  addItem(payload: AddCartItemRequest) {
    return axiosClient.post<ApiResponse<{ cartItemId: number }>>('/cart/items', payload);
  },
  updateItem(id: number, payload: UpdateCartItemRequest) {
    return axiosClient.put<ApiResponse<null>>(`/cart/items/${id}`, payload);
  },
  deleteItem(id: number) {
    return axiosClient.delete<ApiResponse<null>>(`/cart/items/${id}`);
  },
};

