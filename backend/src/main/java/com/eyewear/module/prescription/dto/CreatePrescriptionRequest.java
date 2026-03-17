package com.eyewear.module.prescription.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePrescriptionRequest {
    private String rightSphere;
    private String rightCylinder;
    private String rightAxis;
    private String leftSphere;
    private String leftCylinder;
    private String leftAxis;

    @NotBlank
    private String pd;

    private String note;
    private String fileUrl;
}

