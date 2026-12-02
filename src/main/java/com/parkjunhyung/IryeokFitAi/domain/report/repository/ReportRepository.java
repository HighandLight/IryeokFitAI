package com.parkjunhyung.IryeokFitAi.domain.report.repository;

import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUserId(Long userId);

    // 피드백 생성 실패 시각만 갱신 (롤백된 엔티티를 merge하지 않기 위해 UPDATE 쿼리 사용)
    @Modifying(clearAutomatically = true)
    @Query("""
            update Report r
               set r.feedbackRequestedAt = :requestedAt,
                   r.feedbackFailedAt = :failedAt
             where r.id = :reportId""")
    int recordFeedbackFailure(@Param("reportId") Long reportId,
                              @Param("requestedAt") LocalDateTime requestedAt,
                              @Param("failedAt") LocalDateTime failedAt);
}
