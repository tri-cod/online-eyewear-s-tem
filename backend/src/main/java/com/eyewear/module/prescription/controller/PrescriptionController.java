package com.eyewear.module.prescription.controller;

import com.eyewear.common.response.ApiResponse;
import com.eyewear.common.util.SecurityUtil;
import com.eyewear.module.prescription.dto.CreatePrescriptionRequest;
import com.eyewear.module.prescription.dto.PrescriptionDetailResponse;
import com.eyewear.module.prescription.dto.PrescriptionSummaryResponse;
import com.eyewear.module.prescription.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prescriptions")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    @PostMapping
    public ResponseEntity<ApiResponse<PrescriptionSummaryResponse>> create(
            @Valid @RequestBody CreatePrescriptionRequest request) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Prescription created", prescriptionService.create(userId, request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PrescriptionSummaryResponse>>> getMyPrescriptions() {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Prescriptions fetched",
                prescriptionService.getMyPrescriptions(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PrescriptionDetailResponse>> getDetail(@PathVariable Long id) {
        Long userId = SecurityUtil.getCurrentUserId().orElseThrow();
        return ResponseEntity.ok(ApiResponse.success("Prescription detail fetched",
                prescriptionService.getMyPrescriptionDetail(userId, id)));
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, String>>> upload(@RequestParam("file") MultipartFile file) {
        String url = prescriptionService.upload(file);
        return ResponseEntity.ok(ApiResponse.success("File uploaded", Map.of("fileUrl", url)));
    }
}

