package com.codeledger.service;

import com.codeledger.dto.TechnicalDebtResponse;
import com.codeledger.entity.CodeReview;
import com.codeledger.entity.CodeReviewFinding;
import com.codeledger.entity.CodeSubmission;
import com.codeledger.entity.Project;
import com.codeledger.entity.User;
import com.codeledger.enums.FindingSeverity;
import com.codeledger.repository.CodeReviewFindingRepository;
import com.codeledger.repository.CodeReviewRepository;
import com.codeledger.repository.CodeSubmissionRepository;
import com.codeledger.repository.ProjectRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TechnicalDebtServiceTests {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private CodeSubmissionRepository submissionRepository;

    @Mock
    private CodeReviewRepository reviewRepository;

    @Mock
    private CodeReviewFindingRepository findingRepository;

    private TechnicalDebtService technicalDebtService;

    private Project project;

    @BeforeEach
    void setUp() {
        technicalDebtService = new TechnicalDebtService(
                projectRepository,
                submissionRepository,
                reviewRepository,
                findingRepository
        );

        project = mock(Project.class);
    }

    private void mockProjectOwner(Long ownerId) {
        User owner = mock(User.class);

        when(project.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(ownerId);

        when(projectRepository.findById(10L))
                .thenReturn(Optional.of(project));
    }

    private void linkReviewToSubmission(
            CodeReview review,
            CodeSubmission submission) {

        when(review.getSubmission()).thenReturn(submission);
    }

    @Test
    void shouldCalculateTechnicalDebtUsingLatestReviewOnly() {

        mockProjectOwner(1L);

        when(project.getId()).thenReturn(10L);
        when(project.getName()).thenReturn("CodeLedger");

        CodeSubmission submission = mock(CodeSubmission.class);
        CodeReview latestReview = mock(CodeReview.class);
        CodeReview previousReview = mock(CodeReview.class);

        when(submission.getId()).thenReturn(20L);

        when(submissionRepository.findByProjectId(10L))
                .thenReturn(List.of(submission));

        linkReviewToSubmission(latestReview, submission);
        linkReviewToSubmission(previousReview, submission);

        when(reviewRepository.findReviewsForSubmissions(List.of(20L)))
                .thenReturn(List.of(latestReview, previousReview));

        when(latestReview.getId()).thenReturn(101L);
        when(latestReview.getQualityScore()).thenReturn(80);
        when(previousReview.getQualityScore()).thenReturn(70);

        List<CodeReviewFinding> findings = List.of(
                createFinding(FindingSeverity.CRITICAL),
                createFinding(FindingSeverity.HIGH),
                createFinding(FindingSeverity.MEDIUM),
                createFinding(FindingSeverity.LOW)
        );

        when(findingRepository.findFindingsForReviews(List.of(101L)))
                .thenReturn(findings);

        TechnicalDebtResponse response =
                technicalDebtService.getProjectTechnicalDebt(10L, 1L);

        assertEquals(10L, response.projectId());
        assertEquals("CodeLedger", response.projectName());

        assertEquals(1, response.totalSubmissions());
        assertEquals(1, response.reviewedSubmissions());

        assertEquals(4, response.totalFindings());
        assertEquals(1, response.criticalFindings());
        assertEquals(1, response.highFindings());
        assertEquals(1, response.mediumFindings());
        assertEquals(1, response.lowFindings());

        assertEquals(80.0, response.averageQualityScore());
        assertEquals(70.0, response.previousAverageQualityScore());

        assertEquals("IMPROVING", response.trend());

        // 25 + 15 + 8 + 3 = 51
        assertEquals(51, response.debtPoints());
        assertEquals("HIGH", response.debtLevel());

        verify(reviewRepository)
                .findReviewsForSubmissions(List.of(20L));

        verify(findingRepository)
                .findFindingsForReviews(List.of(101L));

        verifyNoMoreInteractions(findingRepository);
    }

    @Test
    void shouldReportDecliningTrendWhenQualityScoreDecreases() {

        TechnicalDebtResponse response = calculateTrend(60, 85);

        assertEquals("DECLINING", response.trend());
        assertEquals(60.0, response.averageQualityScore());
        assertEquals(85.0, response.previousAverageQualityScore());
    }

    @Test
    void shouldReportStableTrendWhenQualityScoresAreEqual() {

        TechnicalDebtResponse response = calculateTrend(80, 80);

        assertEquals("STABLE", response.trend());
    }

    @Test
    void shouldReportInsufficientDataWhenNoPreviousReviewExists() {

        mockProjectOwner(1L);

        CodeSubmission submission = mock(CodeSubmission.class);
        CodeReview latestReview = mock(CodeReview.class);

        when(submission.getId()).thenReturn(20L);

        when(submissionRepository.findByProjectId(10L))
                .thenReturn(List.of(submission));

        linkReviewToSubmission(latestReview, submission);

        when(reviewRepository.findReviewsForSubmissions(List.of(20L)))
                .thenReturn(List.of(latestReview));

        when(latestReview.getQualityScore()).thenReturn(90);
        when(latestReview.getId()).thenReturn(101L);

        when(findingRepository.findFindingsForReviews(List.of(101L)))
                .thenReturn(List.of());

        TechnicalDebtResponse response =
                technicalDebtService.getProjectTechnicalDebt(10L, 1L);

        assertEquals(90.0, response.averageQualityScore());
        assertEquals(0.0, response.previousAverageQualityScore());
        assertEquals("INSUFFICIENT_DATA", response.trend());
    }

    @Test
    void shouldReturnZeroMetricsForProjectWithoutSubmissions() {

        mockProjectOwner(1L);

        when(submissionRepository.findByProjectId(10L))
                .thenReturn(List.of());

        TechnicalDebtResponse response =
                technicalDebtService.getProjectTechnicalDebt(10L, 1L);

        assertEquals(0, response.totalSubmissions());
        assertEquals(0, response.reviewedSubmissions());
        assertEquals(0, response.totalFindings());

        assertEquals(0, response.criticalFindings());
        assertEquals(0, response.highFindings());
        assertEquals(0, response.mediumFindings());
        assertEquals(0, response.lowFindings());

        assertEquals(0.0, response.averageQualityScore());
        assertEquals(0.0, response.previousAverageQualityScore());

        assertEquals("INSUFFICIENT_DATA", response.trend());

        assertEquals(0, response.debtPoints());
        assertEquals("LOW", response.debtLevel());

        verifyNoInteractions(reviewRepository);
        verifyNoInteractions(findingRepository);
    }

    @Test
    void shouldIgnoreSubmissionsWithoutReviewsInQualityCalculations() {

        mockProjectOwner(1L);

        CodeSubmission submission = mock(CodeSubmission.class);

        when(submission.getId()).thenReturn(20L);

        when(submissionRepository.findByProjectId(10L))
                .thenReturn(List.of(submission));

        when(reviewRepository.findReviewsForSubmissions(List.of(20L)))
                .thenReturn(List.of());

        TechnicalDebtResponse response =
                technicalDebtService.getProjectTechnicalDebt(10L, 1L);

        assertEquals(1, response.totalSubmissions());
        assertEquals(0, response.reviewedSubmissions());
        assertEquals(0.0, response.averageQualityScore());

        assertEquals("INSUFFICIENT_DATA", response.trend());

        verifyNoInteractions(findingRepository);
    }

    @Test
    void shouldReturnNotFoundWhenProjectDoesNotExist() {

        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> technicalDebtService.getProjectTechnicalDebt(99L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(submissionRepository);
        verifyNoInteractions(reviewRepository);
        verifyNoInteractions(findingRepository);
    }

    @Test
    void shouldRejectAccessWhenUserDoesNotOwnProject() {

        mockProjectOwner(2L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> technicalDebtService.getProjectTechnicalDebt(10L, 1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verifyNoInteractions(submissionRepository);
        verifyNoInteractions(reviewRepository);
        verifyNoInteractions(findingRepository);
    }

    private TechnicalDebtResponse calculateTrend(
            int currentScore,
            int previousScore) {

        mockProjectOwner(1L);

        CodeSubmission submission = mock(CodeSubmission.class);
        CodeReview latestReview = mock(CodeReview.class);
        CodeReview previousReview = mock(CodeReview.class);

        when(submission.getId()).thenReturn(20L);

        when(submissionRepository.findByProjectId(10L))
                .thenReturn(List.of(submission));

        linkReviewToSubmission(latestReview, submission);
        linkReviewToSubmission(previousReview, submission);

        when(reviewRepository.findReviewsForSubmissions(List.of(20L)))
                .thenReturn(List.of(latestReview, previousReview));

        when(latestReview.getId()).thenReturn(101L);
        when(latestReview.getQualityScore()).thenReturn(currentScore);
        when(previousReview.getQualityScore()).thenReturn(previousScore);

        when(findingRepository.findFindingsForReviews(List.of(101L)))
                .thenReturn(List.of());

        return technicalDebtService.getProjectTechnicalDebt(10L, 1L);
    }

    private CodeReviewFinding createFinding(FindingSeverity severity) {

        return new CodeReviewFinding(
                "TEST-RULE",
                "Test finding",
                "Test description",
                "Test recommendation",
                severity,
                1,
                null
        );
    }
}
