import axiosClient, { ApiResponse } from './axiosClient';
import type {
  CheckoutRequest,
  CheckoutResult,
  OrderDetail,
  OrderListItem,
  OrderStatus,
} from '../types/order';
import type { PageData } from '../types/product';

export const orderApi = {
  checkout(payload: CheckoutRequest) {
    return axiosClient.post<ApiResponse<CheckoutResult>>('/orders/checkout', payload);
  },
  getMyOrders(params: { page?: number; size?: number; status?: OrderStatus }) {
    return axiosClient.get<ApiResponse<PageData<OrderListItem>>>('/orders/my-orders', { params });
  },
  getById(id: number) {
    return axiosClient.get<ApiResponse<OrderDetail>>(`/orders/${id}`);
  },
  cancel(id: number, reason?: string) {
    return axiosClient.put<ApiResponse<null>>(`/orders/${id}/cancel`, reason ? { reason } : {});
  },
  createReturnRequest(id: number, payload: { reason: string; description?: string }) {
    return axiosClient.post<ApiResponse<unknown>>(`/orders/${id}/return-request`, payload);
  },
};

