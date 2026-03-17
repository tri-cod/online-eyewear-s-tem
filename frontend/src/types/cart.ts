import type { LensSummary } from './shared';

export type OrderType = 'IN_STOCK' | 'PRE_ORDER' | 'PRESCRIPTION_ORDER';

export interface CartItem {
  id: number;
  productVariantId: number;
  productName: string;
  color?: string | null;
  size?: string | null;
  thumbnail?: string | null;
  lens?: LensSummary | null;
  prescriptionId?: number | null;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  orderType: OrderType;
}

export interface Cart {
  id: number;
  userId: number;
  items: CartItem[];
  totalAmount: number;
  totalItems: number;
  updatedAt: string;
}

export interface AddCartItemRequest {
  productVariantId: number;
  lensId?: number | null;
  prescriptionId?: number | null;
  quantity: number;
  orderType: OrderType;
}

export interface UpdateCartItemRequest {
  quantity: number;
}

