import axios, { AxiosError } from "axios";
import { storage } from "../utils/storage";

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface ApiErrorItem {
  field?: string | null;
  message: string;
}

export interface ApiError {
  message: string;
  errors?: ApiErrorItem[];
  status?: number;
}

const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api",
  headers: {
    "Content-Type": "application/json",
  },
});

axiosClient.interceptors.request.use((config) => {
  const token = storage.getAccessToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiError>) => {
    if (error.response?.status === 401) {
      storage.clearAuth();
    }
    return Promise.reject(error);
  }
);

export default axiosClient;