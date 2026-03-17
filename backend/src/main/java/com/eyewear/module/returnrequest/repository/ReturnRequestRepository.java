package com.eyewear.module.returnrequest.repository;

import com.eyewear.module.returnrequest.entity.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {
    Optional<ReturnRequest> findByOrderId(Long orderId);
    Optional<ReturnRequest> findByOrderIdAndOrderUserId(Long orderId, Long userId);
}

