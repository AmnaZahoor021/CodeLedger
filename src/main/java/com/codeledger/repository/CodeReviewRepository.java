package com.codeledger.repository;

import com.codeledger.entity.CodeReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CodeReviewRepository
        extends JpaRepository<CodeReview, Long> {

    List<CodeReview> findBySubmissionIdOrderByCreatedAtDesc(
            Long submissionId);

    Optional<CodeReview> findByIdAndSubmissionProjectUserId(
            Long reviewId,
            Long userId);

    @Query("""
            SELECT review
            FROM CodeReview review
            WHERE review.submission.id IN :submissionIds
            ORDER BY review.submission.id ASC,
                     review.createdAt DESC,
                     review.id DESC
            """)
    List<CodeReview> findReviewsForSubmissions(
            @Param("submissionIds") Collection<Long> submissionIds);
}
