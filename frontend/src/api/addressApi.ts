import axiosClient, { ApiResponse } from './axiosClient';
import type { Address } from '../types/shared';

export interface AddressPayload {
  receiverName: string;
  receiverPhone: string;
  province: string;
  district: string;
  ward: string;
  detailAddress: string;
  isDefault: boolean;
}

export const addressApi = {
  getMyAddresses() {
    return axiosClient.get<ApiResponse<Address[]>>('/addresses/my');
  },
  create(payload: AddressPayload) {
    return axiosClient.post<ApiResponse<Address>>('/addresses', payload);
  },
  update(id: number, payload: AddressPayload) {
    return axiosClient.put<ApiResponse<Address>>(`/addresses/${id}`, payload);
  },
  remove(id: number) {
    return axiosClient.delete<ApiResponse<null>>(`/addresses/${id}`);
  },
};

