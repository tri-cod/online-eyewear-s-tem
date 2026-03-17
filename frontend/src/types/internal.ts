import type { OrderStatus, PaymentStatus } from './order';
import type { OrderType } from './cart';

// ─── Staff Order types ───────────────────────────────────────────────────────

export interface StaffOrderListItem {
  id: number;
  orderCode: string;
  customerId: number;
  customerName: string;
  customerEmail: string;
  orderType: OrderType;
  status: OrderStatus;
  paymentStatus: PaymentStatus;
  totalAmount: number;
  createdAt: string;
}

export interface ReviewPrescriptionRequest {
  prescriptionStatus: 'SUBMITTED' | 'APPROVED' | 'REJECTED' | 'NEED_MORE_INFO';
  reviewNote?: string | null;
}

export interface UpdateOrderStatusRequest {
  status: OrderStatus;
  note?: string | null;
}

// ─── Manager types ───────────────────────────────────────────────────────────

export interface DashboardData {
  totalOrders: number;
  completedOrders: number;
  pendingOrders: number;
  cancelledOrders: number;
  revenue: number;
  totalCustomers: number;
  lowStockProducts: number;
}

export interface Promotion {
  id: number;
  name: string;
  code: string;
  discountType: 'PERCENT' | 'FIXED';
  discountValue: number;
  startDate: string;
  endDate: string;
  minOrderValue: number;
  status: string;
}

export interface CreatePromotionRequest {
  name: string;
  code: string;
  discountType: 'PERCENT' | 'FIXED';
  discountValue: number;
  startDate: string;
  endDate: string;
  minOrderValue?: number;
  status?: 'ACTIVE' | 'INACTIVE';
}

export interface CreateProductVariantRequest {
  color?: string | null;
  size?: string | null;
  stockQuantity: number;
  basePrice: number;
  salePrice?: number | null;
  status?: 'ACTIVE' | 'INACTIVE' | 'OUT_OF_STOCK';
}

export interface CreateProductImageRequest {
  imageUrl: string;
  isThumbnail?: boolean;
  sortOrder?: number;
}

export interface CreateProductRequest {
  name: string;
  sku: string;
  description?: string | null;
  brand?: string | null;
  gender?: string | null;
  frameMaterial?: string | null;
  shape?: string | null;
  status?: 'ACTIVE' | 'INACTIVE';
  categoryId: number;
  images?: CreateProductImageRequest[];
  variants: CreateProductVariantRequest[];
}

// ─── Admin types ─────────────────────────────────────────────────────────────

import type { RoleName, UserStatus } from './auth';

export interface AdminUserItem {
  id: number;
  fullName: string;
  email: string;
  phone?: string | null;
  role: RoleName;
  status: UserStatus;
  createdAt: string;
}

export interface UpdateUserRoleRequest {
  roleName: RoleName;
}

export interface UpdateUserStatusRequest {
  status: UserStatus;
}
