package com.eyewear.module.prescription.service;

import com.eyewear.module.prescription.dto.CreatePrescriptionRequest;
import com.eyewear.module.prescription.dto.PrescriptionDetailResponse;
import com.eyewear.module.prescription.dto.PrescriptionSummaryResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PrescriptionService {
    PrescriptionSummaryResponse create(Long userId, CreatePrescriptionRequest request);
    List<PrescriptionSummaryResponse> getMyPrescriptions(Long userId);
    PrescriptionDetailResponse getMyPrescriptionDetail(Long userId, Long id);
    String upload(MultipartFile file);
}

