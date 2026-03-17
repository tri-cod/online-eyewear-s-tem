export interface LensSummary {
  id: number;
  name: string;
  type?: string | null;
  coatingType?: string | null;
  price: number;
}

export interface Address {
  id: number;
  receiverName: string;
  receiverPhone: string;
  province: string;
  district: string;
  ward: string;
  detailAddress: string;
  isDefault: boolean;
}

export interface PrescriptionSummary {
  id: number;
  rightSphere?: string | null;
  leftSphere?: string | null;
  pd: string;
  status: 'SUBMITTED' | 'APPROVED' | 'REJECTED' | 'NEED_MORE_INFO';
  createdAt: string;
}

