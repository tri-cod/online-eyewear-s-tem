package com.eyewear.module.promotion.repository;

import com.eyewear.module.promotion.entity.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    Optional<Promotion> findByCode(String code);
    boolean existsByCode(String code);

    Optional<Promotion> findByCodeAndStatus(String code, String status);

    @Query("SELECT p FROM Promotion p WHERE " +
           "(:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%',:keyword,'%')) OR LOWER(p.code) LIKE LOWER(CONCAT('%',:keyword,'%'))) " +
           "AND (:status IS NULL OR UPPER(p.status) = UPPER(:status))")
    Page<Promotion> findWithFilters(@Param("keyword") String keyword,
                                    @Param("status") String status,
                                    Pageable pageable);
}
