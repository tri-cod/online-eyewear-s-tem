package com.eyewear.module.prescription.service.impl;

import com.eyewear.common.exception.ResourceNotFoundException;
import com.eyewear.module.prescription.dto.CreatePrescriptionRequest;
import com.eyewear.module.prescription.dto.PrescriptionDetailResponse;
import com.eyewear.module.prescription.dto.PrescriptionSummaryResponse;
import com.eyewear.module.prescription.entity.Prescription;
import com.eyewear.module.prescription.repository.PrescriptionRepository;
import com.eyewear.module.prescription.service.PrescriptionService;
import com.eyewear.module.user.entity.User;
import com.eyewear.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public PrescriptionSummaryResponse create(Long userId, CreatePrescriptionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Prescription prescription = Prescription.builder()
                .user(user)
                .rightSphere(request.getRightSphere())
                .rightCylinder(request.getRightCylinder())
                .rightAxis(request.getRightAxis())
                .leftSphere(request.getLeftSphere())
                .leftCylinder(request.getLeftCylinder())
                .leftAxis(request.getLeftAxis())
                .pd(request.getPd())
                .note(request.getNote())
                .fileUrl(request.getFileUrl())
                .build();

        return toSummary(prescriptionRepository.save(prescription));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrescriptionSummaryResponse> getMyPrescriptions(Long userId) {
        return prescriptionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PrescriptionDetailResponse getMyPrescriptionDetail(Long userId, Long id) {
        Prescription p = prescriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", "id", id));

        return PrescriptionDetailResponse.builder()
                .id(p.getId())
                .rightSphere(p.getRightSphere())
                .rightCylinder(p.getRightCylinder())
                .rightAxis(p.getRightAxis())
                .leftSphere(p.getLeftSphere())
                .leftCylinder(p.getLeftCylinder())
                .leftAxis(p.getLeftAxis())
                .pd(p.getPd())
                .note(p.getNote())
                .fileUrl(p.getFileUrl())
                .status(p.getStatus().name())
                .reviewNote(p.getReviewNote())
                .reviewedAt(p.getReviewedAt())
                .reviewedBy(p.getReviewedBy())
                .createdAt(p.getCreatedAt())
                .build();
    }

    @Override
    public String upload(MultipartFile file) {
        String original = file.getOriginalFilename() == null ? "prescription.bin" : file.getOriginalFilename();
        return "/uploads/prescriptions/" + UUID.randomUUID() + "-" + original;
    }

    private PrescriptionSummaryResponse toSummary(Prescription p) {
        return PrescriptionSummaryResponse.builder()
                .id(p.getId())
                .rightSphere(p.getRightSphere())
                .leftSphere(p.getLeftSphere())
                .pd(p.getPd())
                .status(p.getStatus().name())
                .createdAt(p.getCreatedAt())
                .build();
    }
}

