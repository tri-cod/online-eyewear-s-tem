import axiosClient, { ApiResponse } from './axiosClient';
import type { PrescriptionSummary } from '../types/shared';

export interface CreatePrescriptionPayload {
  rightSphere?: string;
  rightCylinder?: string;
  rightAxis?: string;
  leftSphere?: string;
  leftCylinder?: string;
  leftAxis?: string;
  pd: string;
  note?: string;
  fileUrl?: string;
}

export const prescriptionApi = {
  getMine() {
    return axiosClient.get<ApiResponse<PrescriptionSummary[]>>('/prescriptions');
  },
  create(payload: CreatePrescriptionPayload) {
    return axiosClient.post<ApiResponse<PrescriptionSummary>>('/prescriptions', payload);
  },
  upload(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return axiosClient.post<ApiResponse<{ fileUrl: string }>>('/prescriptions/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

