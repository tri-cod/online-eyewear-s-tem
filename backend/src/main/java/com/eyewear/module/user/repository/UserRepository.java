package com.eyewear.module.user.repository;

import com.eyewear.common.constant.RoleName;
import com.eyewear.common.constant.UserStatus;
import com.eyewear.module.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN u.roles r WHERE " +
           "(:keyword IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%',:keyword,'%')) " +
           "  OR LOWER(u.fullName) LIKE LOWER(CONCAT('%',:keyword,'%')) " +
           "  OR LOWER(COALESCE(u.phone, '')) LIKE LOWER(CONCAT('%',:keyword,'%'))) " +
           "AND (:status IS NULL OR u.status = :status) " +
           "AND (:roleName IS NULL OR r.name = :roleName)")
    Page<User> findWithFilters(@Param("keyword") String keyword,
                               @Param("status") UserStatus status,
                               @Param("roleName") RoleName roleName,
                               Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName")
    long countByRoleName(@Param("roleName") RoleName roleName);
}
