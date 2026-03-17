import axiosClient, { ApiResponse } from './axiosClient';
import type { OrderStatus } from '../types/order';
import type { OrderType } from '../types/cart';
import type {
  ReviewPrescriptionRequest,
  StaffOrderListItem,
  UpdateOrderStatusRequest,
} from '../types/internal';
import type { PageData } from '../types/product';

export const staffApi = {
  getOrders(params: {
    page?: number;
    size?: number;
    status?: OrderStatus;
    orderType?: OrderType;
    keyword?: string;
  }) {
    return axiosClient.get<ApiResponse<PageData<StaffOrderListItem>>>('/staff/orders', { params });
  },

  reviewPrescription(orderId: number, payload: ReviewPrescriptionRequest) {
    return axiosClient.put<ApiResponse<null>>(`/staff/orders/${orderId}/review-prescription`, payload);
  },

  updateStatus(orderId: number, payload: UpdateOrderStatusRequest) {
    return axiosClient.put<ApiResponse<null>>(`/staff/orders/${orderId}/status`, payload);
  },

  confirm(orderId: number) {
    return axiosClient.put<ApiResponse<null>>(`/staff/orders/${orderId}/confirm`);
  },
};

