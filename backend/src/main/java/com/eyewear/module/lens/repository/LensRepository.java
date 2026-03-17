package com.eyewear.module.lens.repository;

import com.eyewear.module.lens.entity.Lens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LensRepository extends JpaRepository<Lens, Long> {
    List<Lens> findByActiveTrue();
}

