package com.eyewear.module.prescription.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PrescriptionDetailResponse {
    private Long id;
    private String rightSphere;
    private String rightCylinder;
    private String rightAxis;
    private String leftSphere;
    private String leftCylinder;
    private String leftAxis;
    private String pd;
    private String note;
    private String fileUrl;
    private String status;
    private String reviewNote;
    private LocalDateTime reviewedAt;
    private Long reviewedBy;
    private LocalDateTime createdAt;
}

