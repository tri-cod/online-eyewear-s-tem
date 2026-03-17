package com.eyewear.module.prescription.repository;

import com.eyewear.common.constant.PrescriptionStatus;
import com.eyewear.module.prescription.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Prescription> findByIdAndUserId(Long id, Long userId);
    List<Prescription> findByStatus(PrescriptionStatus status);
}

