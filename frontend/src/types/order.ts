import type { Address } from './shared';
import type { OrderType } from './cart';

export type OrderStatus =
  | 'PENDING'
  | 'WAITING_PRESCRIPTION_REVIEW'
  | 'PRESCRIPTION_NEEDS_UPDATE'
  | 'CONFIRMED'
  | 'PROCESSING'
  | 'WAITING_FOR_RESTOCK'
  | 'READY_TO_SHIP'
  | 'SHIPPING'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'RETURN_REQUESTED'
  | 'REFUNDED';

export type PaymentStatus = 'UNPAID' | 'PAID' | 'FAILED' | 'REFUNDED';

export interface OrderListItem {
  id: number;
  orderCode: string;
  orderType: OrderType;
  status: OrderStatus;
  paymentStatus: PaymentStatus;
  totalAmount: number;
  createdAt: string;
}

export interface OrderItemDetail {
  id: number;
  productVariantId: number;
  productName: string;
  color?: string | null;
  size?: string | null;
  lensName?: string | null;
  prescriptionId?: number | null;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  itemType: OrderType;
}

export interface OrderDetail {
  id: number;
  orderCode: string;
  orderType: OrderType;
  status: OrderStatus;
  paymentMethod: string;
  paymentStatus: PaymentStatus;
  address: Address;
  items: OrderItemDetail[];
  subtotal: number;
  discountAmount: number;
  shippingFee: number;
  totalAmount: number;
  note?: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CheckoutRequest {
  addressId: number;
  paymentMethod: 'COD' | 'MOCK_BANKING';
  promotionCode?: string | null;
  note?: string | null;
}

export interface CheckoutResult {
  orderId: number;
  orderCode: string;
  status: OrderStatus;
  totalAmount: number;
}

