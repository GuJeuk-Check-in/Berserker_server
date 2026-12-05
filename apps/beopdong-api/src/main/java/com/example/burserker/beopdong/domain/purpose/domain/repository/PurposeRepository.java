package com.example.burserker.beopdong.domain.purpose.domain.repository;

import com.example.burserker.beopdong.domain.purpose.domain.Purpose;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PurposeRepository extends JpaRepository<Purpose, Long> {

    Optional<Purpose> findByIdAndDeletedFalse(Long id);

    List<Purpose> findAllByIdInAndDeletedFalse(List<Long> ids);

    long countByOrganIdAndDeletedFalse(Long organId);

    Optional<Purpose> findFirstByPurposeNameAndDeletedFalseOrderByIdAsc(String purposeName);

    List<Purpose> findAllByOrganIdAndDeletedFalseAndPurposeIndexGreaterThan(Long organId, int purposeIndex);

    List<Purpose> findAllByDeletedFalseOrderByPurposeIndexAsc();

    Optional<Purpose> findFirstByOrganIdAndDeletedFalseOrderByPurposeIndexDesc(Long organId);
}
