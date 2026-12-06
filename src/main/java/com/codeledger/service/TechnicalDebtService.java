package com.codeledger.service;

import com.codeledger.dto.TechnicalDebtResponse;
import com.codeledger.entity.CodeReview;
import com.codeledger.entity.CodeReviewFinding;
import com.codeledger.entity.CodeSubmission;
import com.codeledger.entity.Project;
import com.codeledger.enums.FindingSeverity;
import com.codeledger.repository.CodeReviewFindingRepository;
import com.codeledger.repository.CodeReviewRepository;
import com.codeledger.repository.CodeSubmissionRepository;
import com.codeledger.repository.ProjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TechnicalDebtService {

    private final ProjectRepository projectRepository;
    private final CodeSubmissionRepository submissionRepository;
    private final CodeReviewRepository reviewRepository;
    private final CodeReviewFindingRepository findingRepository;

    public TechnicalDebtService(
            ProjectRepository projectRepository,
            CodeSubmissionRepository submissionRepository,
            CodeReviewRepository reviewRepository,
            CodeReviewFindingRepository findingRepository) {

        this.projectRepository = projectRepository;
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
        this.findingRepository = findingRepository;
    }

    @Transactional(readOnly = true)
    public TechnicalDebtResponse getProjectTechnicalDebt(
            Long projectId,
            Long userId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"
                ));

        if (!project.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to access this project"
            );
        }

        List<CodeSubmission> submissions =
                submissionRepository.findByProjectId(projectId);

        if (submissions.isEmpty()) {
            return createEmptyResponse(project);
        }

        List<Long> submissionIds = submissions.stream()
                .map(CodeSubmission::getId)
                .toList();

        // Fetch all reviews in one query, newest first per submission.
        List<CodeReview> allReviews =
                reviewRepository.findReviewsForSubmissions(submissionIds);

        Map<Long, List<CodeReview>> reviewsBySubmission =
                new HashMap<>();

        for (CodeReview review : allReviews) {
            Long submissionId = review.getSubmission().getId();

            reviewsBySubmission
                    .computeIfAbsent(
                            submissionId,
                            ignored -> new ArrayList<>()
                    )
                    .add(review);
        }

        List<CodeReview> latestReviews = new ArrayList<>();

        int comparableReviewCount = 0;
        int comparableCurrentScoreTotal = 0;
        int previousScoreTotal = 0;
        int currentScoreTotal = 0;

        for (CodeSubmission submission : submissions) {

            List<CodeReview> reviews =
                    reviewsBySubmission.get(submission.getId());

            if (reviews == null || reviews.isEmpty()) {
                continue;
            }

            // Query ordering guarantees latest review is first.
            CodeReview latestReview = reviews.get(0);
            latestReviews.add(latestReview);

            currentScoreTotal += latestReview.getQualityScore();

            if (reviews.size() > 1) {
                comparableCurrentScoreTotal +=
                        latestReview.getQualityScore();

                previousScoreTotal +=
                        reviews.get(1).getQualityScore();

                comparableReviewCount++;
            }
        }

        // Fetch findings for all latest reviews in one query.
        List<Long> latestReviewIds = latestReviews.stream()
                .map(CodeReview::getId)
                .toList();

        List<CodeReviewFinding> latestFindings =
                latestReviewIds.isEmpty()
                        ? List.of()
                        : findingRepository.findFindingsForReviews(
                                latestReviewIds
                        );

        int criticalFindings = 0;
        int highFindings = 0;
        int mediumFindings = 0;
        int lowFindings = 0;
        int debtPoints = 0;

        for (CodeReviewFinding finding : latestFindings) {

            FindingSeverity severity = finding.getSeverity();

            if (severity == FindingSeverity.CRITICAL) {
                criticalFindings++;
                debtPoints += 25;

            } else if (severity == FindingSeverity.HIGH) {
                highFindings++;
                debtPoints += 15;

            } else if (severity == FindingSeverity.MEDIUM) {
                mediumFindings++;
                debtPoints += 8;

            } else if (severity == FindingSeverity.LOW) {
                lowFindings++;
                debtPoints += 3;
            }
        }

        int reviewedSubmissions = latestReviews.size();

        double averageQualityScore = reviewedSubmissions == 0
                ? 0.0
                : roundToTwoDecimals(
                        (double) currentScoreTotal / reviewedSubmissions
                );

        double previousAverageQualityScore = comparableReviewCount == 0
                ? 0.0
                : roundToTwoDecimals(
                        (double) previousScoreTotal / comparableReviewCount
                );

        double comparableCurrentAverage = comparableReviewCount == 0
                ? 0.0
                : roundToTwoDecimals(
                        (double) comparableCurrentScoreTotal
                                / comparableReviewCount
                );

        String trend = calculateTrend(
                comparableReviewCount,
                comparableCurrentAverage,
                previousAverageQualityScore
        );

        String debtLevel = calculateDebtLevel(debtPoints);

        return new TechnicalDebtResponse(
                project.getId(),
                project.getName(),
                submissions.size(),
                reviewedSubmissions,
                latestFindings.size(),
                criticalFindings,
                highFindings,
                mediumFindings,
                lowFindings,
                averageQualityScore,
                previousAverageQualityScore,
                trend,
                debtPoints,
                debtLevel
        );
    }

    private TechnicalDebtResponse createEmptyResponse(Project project) {

        return new TechnicalDebtResponse(
                project.getId(),
                project.getName(),
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0.0,
                0.0,
                "INSUFFICIENT_DATA",
                0,
                "LOW"
        );
    }

    private String calculateTrend(
            int comparableReviewCount,
            double currentAverage,
            double previousAverage) {

        if (comparableReviewCount == 0) {
            return "INSUFFICIENT_DATA";
        }

        if (currentAverage > previousAverage) {
            return "IMPROVING";
        }

        if (currentAverage < previousAverage) {
            return "DECLINING";
        }

        return "STABLE";
    }

    private String calculateDebtLevel(int debtPoints) {

        if (debtPoints >= 100) {
            return "CRITICAL";
        }

        if (debtPoints >= 50) {
            return "HIGH";
        }

        if (debtPoints >= 20) {
            return "MODERATE";
        }

        return "LOW";
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
