package com.codeledger.repository;

import com.codeledger.entity.CodeReviewFinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CodeReviewFindingRepository
        extends JpaRepository<CodeReviewFinding, Long> {

    List<CodeReviewFinding> findByReviewIdOrderBySeverityAsc(
            Long reviewId);

    @Query("""
            SELECT finding
            FROM CodeReviewFinding finding
            WHERE finding.review.id IN :reviewIds
            """)
    List<CodeReviewFinding> findFindingsForReviews(
            @Param("reviewIds") Collection<Long> reviewIds);
}
