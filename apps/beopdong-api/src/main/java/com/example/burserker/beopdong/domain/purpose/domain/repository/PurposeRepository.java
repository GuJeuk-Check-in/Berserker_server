package com.example.burserker.beopdong.domain.purpose.domain.repository;

import com.example.burserker.beopdong.domain.purpose.domain.Purpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PurposeRepository extends JpaRepository<Purpose, Long> {

    @Query("""
            SELECT COUNT(p) > 0 FROM Purpose p
            WHERE p.organ.id = :organId AND p.deleted = false
              AND TRIM(p.purposeName) = :purposeName
              AND (:excludedId IS NULL OR p.id <> :excludedId)
            """)
    boolean existsDuplicateName(@Param("organId") Long organId,
                                @Param("purposeName") String purposeName,
                                @Param("excludedId") Long excludedId);

    Optional<Purpose> findByIdAndDeletedFalse(Long id);

    List<Purpose> findAllByIdInAndDeletedFalse(List<Long> ids);

    long countByOrganIdAndDeletedFalse(Long organId);

    Optional<Purpose> findFirstByPurposeNameAndDeletedFalseOrderByIdAsc(String purposeName);

    List<Purpose> findAllByOrganIdAndDeletedFalseAndPurposeIndexGreaterThan(Long organId, int purposeIndex);

    List<Purpose> findAllByDeletedFalseOrderByPurposeIndexAsc();

    Optional<Purpose> findFirstByOrganIdAndDeletedFalseOrderByPurposeIndexDesc(Long organId);
}
