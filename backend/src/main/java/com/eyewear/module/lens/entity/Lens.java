package com.eyewear.module.lens.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lenses")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Lens {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "lens_type")
    private String lensType;

    @Column(name = "index_value", length = 10)
    private String indexValue;

    private String coating;

    @Column(name = "base_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice;

    @Builder.Default
    private boolean active = true;
}

