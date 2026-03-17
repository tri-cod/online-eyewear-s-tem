package com.eyewear.module.order.dto;

import lombok.Data;

@Data
public class ReviewPrescriptionRequest {
    private String prescriptionStatus; // APPROVED | REJECTED | NEED_MORE_INFO
    private String reviewNote;
}

