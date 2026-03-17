package com.eyewear.module.lens.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class LensSummaryResponse {
    private Long id;
    private String name;
    private String lensType;
    private String indexValue;
    private String coating;
    private BigDecimal basePrice;
}

