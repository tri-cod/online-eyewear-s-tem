import axiosClient, { ApiResponse } from './axiosClient';
import type {
  CurrentUser,
  LoginRequest,
  LoginResponse,
  RegisterRequest,
} from '../types/auth';

export const authApi = {
  register(payload: RegisterRequest) {
    return axiosClient.post<ApiResponse<CurrentUser>>('/auth/register', payload);
  },
  login(payload: LoginRequest) {
    return axiosClient.post<ApiResponse<LoginResponse>>('/auth/login', payload);
  },
  me() {
    return axiosClient.get<ApiResponse<CurrentUser>>('/auth/me');
  },
};

