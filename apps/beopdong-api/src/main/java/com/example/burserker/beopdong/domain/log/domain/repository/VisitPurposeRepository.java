package com.example.burserker.beopdong.domain.log.domain.repository;

import com.example.burserker.beopdong.domain.log.domain.VisitPurpose;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VisitPurposeRepository extends JpaRepository<VisitPurpose, Long> {

    @EntityGraph(attributePaths = {"log", "purpose"})
    @Query("SELECT vp FROM VisitPurpose vp WHERE vp.log.deleted = false AND vp.log.visitAt >= :start AND vp.log.visitAt < :end")
    List<VisitPurpose> findExcelPurposes(@Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    @Query("""
            SELECT COUNT(vp) > 0 FROM VisitPurpose vp
            WHERE vp.purpose.id = :purposeId
              AND vp.log.deleted = false
              AND vp.log.checkedOutAt IS NULL
              AND vp.log.visitAt > :activeAfter
              AND vp.log.visitAt <= :now
            """)
    boolean existsActivePurpose(@Param("purposeId") Long purposeId,
                                @Param("activeAfter") LocalDateTime activeAfter,
                                @Param("now") LocalDateTime now);

    boolean existsByLogIdAndPurposeId(Long logId, Long purposeId);

    Optional<VisitPurpose> findByLogIdAndPurposePurposeNameAndPurposeDeletedFalse(Long logId, String purposeName);

    @EntityGraph(attributePaths = "purpose")
    List<VisitPurpose> findAllByLogId(Long logId);

    @EntityGraph(attributePaths = "purpose")
    List<VisitPurpose> findAllByLogIdIn(List<Long> logIds);
}
