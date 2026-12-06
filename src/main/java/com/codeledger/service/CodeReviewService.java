package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import com.codeledger.dto.CodeReviewFindingResponse;
import com.codeledger.dto.CodeReviewResponse;
import com.codeledger.entity.CodeReview;
import com.codeledger.entity.CodeReviewFinding;
import com.codeledger.entity.CodeSubmission;
import com.codeledger.enums.FindingSeverity;
import com.codeledger.repository.CodeReviewFindingRepository;
import com.codeledger.repository.CodeReviewRepository;
import com.codeledger.repository.CodeSubmissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class CodeReviewService {

    private final CodeAnalysisEngine analysisEngine;
    private final CodeSubmissionRepository submissionRepository;
    private final CodeReviewRepository reviewRepository;
    private final CodeReviewFindingRepository findingRepository;

    public CodeReviewService(
            CodeAnalysisEngine analysisEngine,
            CodeSubmissionRepository submissionRepository,
            CodeReviewRepository reviewRepository,
            CodeReviewFindingRepository findingRepository) {

        this.analysisEngine = analysisEngine;
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
        this.findingRepository = findingRepository;
    }

    @Transactional
    public CodeReviewResponse createReview(
            Long projectId,
            Long submissionId,
            Long userId) {

        CodeSubmission submission = findOwnedSubmission(
                projectId, submissionId, userId);

        List<AnalysisFinding> findings = analysisEngine.analyze(
                submission.getLanguage(),
                submission.getSourceCode()
        );

        int qualityScore = calculateQualityScore(findings);
        String summary = createSummary(findings);

        CodeReview review = new CodeReview(
                qualityScore,
                summary,
                submission
        );

        CodeReview savedReview = reviewRepository.save(review);

        List<CodeReviewFinding> savedFindings = findings.stream()
                .map(finding -> new CodeReviewFinding(
                        finding.ruleCode(),
                        finding.title(),
                        finding.description(),
                        finding.recommendation(),
                        finding.severity(),
                        finding.lineNumber(),
                        savedReview
                ))
                .toList();

        findingRepository.saveAll(savedFindings);

        return toResponse(savedReview, savedFindings);
    }

    @Transactional(readOnly = true)
    public List<CodeReviewResponse> getReviews(
            Long projectId,
            Long submissionId,
            Long userId) {

        findOwnedSubmission(projectId, submissionId, userId);

        return reviewRepository
                .findBySubmissionIdOrderByCreatedAtDesc(submissionId)
                .stream()
                .map(review -> toResponse(
                        review,
                        findingRepository.findByReviewIdOrderBySeverityAsc(
                                review.getId()
                        )
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public CodeReviewResponse getReview(
            Long projectId,
            Long submissionId,
            Long reviewId,
            Long userId) {

        findOwnedSubmission(projectId, submissionId, userId);

        CodeReview review = reviewRepository
                .findByIdAndSubmissionProjectUserId(reviewId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Code review not found."
                ));

        if (!review.getSubmission().getId().equals(submissionId)
                || !review.getSubmission().getProject().getId().equals(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Code review not found."
            );
        }

        List<CodeReviewFinding> findings =
                findingRepository.findByReviewIdOrderBySeverityAsc(reviewId);

        return toResponse(review, findings);
    }

    private CodeSubmission findOwnedSubmission(
            Long projectId,
            Long submissionId,
            Long userId) {

        CodeSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Code submission not found."
                ));

        if (!submission.getProject().getId().equals(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Code submission not found."
            );
        }

        if (!submission.getProject().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to access this submission."
            );
        }

        return submission;
    }

    private int calculateQualityScore(List<AnalysisFinding> findings) {

        int penalty = findings.stream()
                .mapToInt(finding -> switch (finding.severity()) {
                    case CRITICAL -> 25;
                    case HIGH -> 15;
                    case MEDIUM -> 8;
                    case LOW -> 3;
                })
                .sum();

        return Math.max(0, 100 - penalty);
    }

    private String createSummary(List<AnalysisFinding> findings) {

        if (findings.isEmpty()) {
            return "Review completed. No issues were detected by the available analysis rules.";
        }

        long critical = countBySeverity(findings, FindingSeverity.CRITICAL);
        long high = countBySeverity(findings, FindingSeverity.HIGH);
        long medium = countBySeverity(findings, FindingSeverity.MEDIUM);
        long low = countBySeverity(findings, FindingSeverity.LOW);

        return "Review completed. Found " + findings.size()
                + " issue(s): " + critical + " critical, "
                + high + " high, " + medium + " medium, and "
                + low + " low severity.";
    }

    private long countBySeverity(
            List<AnalysisFinding> findings,
            FindingSeverity severity) {

        return findings.stream()
                .filter(finding -> finding.severity() == severity)
                .count();
    }

    private CodeReviewResponse toResponse(
            CodeReview review,
            List<CodeReviewFinding> findings) {

        List<CodeReviewFindingResponse> findingResponses = findings.stream()
                .sorted(Comparator.comparingInt(
                        finding -> severityOrder(finding.getSeverity())))
                .map(finding -> new CodeReviewFindingResponse(
                        finding.getId(),
                        finding.getRuleCode(),
                        finding.getTitle(),
                        finding.getDescription(),
                        finding.getRecommendation(),
                        finding.getSeverity(),
                        finding.getLineNumber()
                ))
                .toList();

        return new CodeReviewResponse(
                review.getId(),
                review.getSubmission().getId(),
                review.getQualityScore(),
                review.getSummary(),
                review.getCreatedAt(),
                findingResponses
        );
    }

    private int severityOrder(FindingSeverity severity) {
        return switch (severity) {
            case CRITICAL -> 1;
            case HIGH -> 2;
            case MEDIUM -> 3;
            case LOW -> 4;
        };
    }
}
