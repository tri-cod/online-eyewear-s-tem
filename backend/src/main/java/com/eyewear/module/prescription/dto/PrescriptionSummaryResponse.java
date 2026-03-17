package com.eyewear.module.prescription.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PrescriptionSummaryResponse {
    private Long id;
    private String rightSphere;
    private String leftSphere;
    private String pd;
    private String status;
    private LocalDateTime createdAt;
}

