package com.eyewear.module.prescription.entity;

import com.eyewear.common.constant.PrescriptionStatus;
import com.eyewear.module.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "right_sphere", length = 10)
    private String rightSphere;

    @Column(name = "right_cylinder", length = 10)
    private String rightCylinder;

    @Column(name = "right_axis", length = 10)
    private String rightAxis;

    @Column(name = "left_sphere", length = 10)
    private String leftSphere;

    @Column(name = "left_cylinder", length = 10)
    private String leftCylinder;

    @Column(name = "left_axis", length = 10)
    private String leftAxis;

    @Column(nullable = false, length = 10)
    private String pd;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "file_url")
    private String fileUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private PrescriptionStatus status = PrescriptionStatus.SUBMITTED;

    @Column(name = "review_note", columnDefinition = "TEXT")
    private String reviewNote;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

