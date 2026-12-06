package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import com.codeledger.dto.CodeReviewResponse;
import com.codeledger.entity.CodeReview;
import com.codeledger.entity.CodeSubmission;
import com.codeledger.entity.Project;
import com.codeledger.entity.User;
import com.codeledger.enums.FindingSeverity;
import com.codeledger.repository.CodeReviewFindingRepository;
import com.codeledger.repository.CodeReviewRepository;
import com.codeledger.repository.CodeSubmissionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CodeReviewServiceTests {

    @Mock
    private CodeAnalysisEngine analysisEngine;

    @Mock
    private CodeSubmissionRepository submissionRepository;

    @Mock
    private CodeReviewRepository reviewRepository;

    @Mock
    private CodeReviewFindingRepository findingRepository;

    @InjectMocks
    private CodeReviewService reviewService;

    @Test
    void shouldCreateReviewAndSaveFindings() {

        CodeSubmission submission = mockOwnedSubmission(10L, 20L, 1L);

        AnalysisFinding finding = new AnalysisFinding(
                "JAVA-SEC-002",
                "Possible hardcoded secret",
                "A possible hardcoded secret was detected.",
                "Use environment variables.",
                FindingSeverity.HIGH,
                2
        );

        when(submissionRepository.findById(20L))
                .thenReturn(Optional.of(submission));

        when(submission.getLanguage()).thenReturn("Java");
        when(submission.getSourceCode()).thenReturn(
                "String password = \"secret123\";"
        );

        when(analysisEngine.analyze("Java",
                "String password = \"secret123\";"))
                .thenReturn(List.of(finding));

        when(reviewRepository.save(any(CodeReview.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CodeReviewResponse response = reviewService.createReview(
                10L, 20L, 1L
        );

        assertNotNull(response);
        assertEquals(85, response.qualityScore());
        assertEquals(20L, response.submissionId());
        assertEquals(1, response.findings().size());
        assertTrue(response.summary().contains("1 issue(s)"));
        assertEquals(
                "JAVA-SEC-002",
                response.findings().get(0).ruleCode()
        );

        verify(reviewRepository).save(any(CodeReview.class));
        verify(findingRepository).saveAll(anyList());
    }

    @Test
    void shouldReturnPerfectScoreWhenNoIssuesAreFound() {

        CodeSubmission submission = mockOwnedSubmission(10L, 20L, 1L);

        when(submissionRepository.findById(20L))
                .thenReturn(Optional.of(submission));

        when(submission.getLanguage()).thenReturn("Java");
        when(submission.getSourceCode()).thenReturn("class Example {}");

        when(analysisEngine.analyze("Java", "class Example {}"))
                .thenReturn(List.of());

        when(reviewRepository.save(any(CodeReview.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CodeReviewResponse response = reviewService.createReview(
                10L, 20L, 1L
        );

        assertEquals(100, response.qualityScore());
        assertTrue(response.findings().isEmpty());
        assertTrue(response.summary().contains("No issues were detected"));

        verify(reviewRepository).save(any(CodeReview.class));
        verify(findingRepository).saveAll(anyList());
    }

    @Test
    void shouldReturnNotFoundWhenSubmissionDoesNotExist() {

        when(submissionRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reviewService.createReview(10L, 99L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(analysisEngine);
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void shouldRejectReviewWhenUserDoesNotOwnSubmission() {

        CodeSubmission submission = mockSubmissionWithOwner(10L, 2L);

        when(submissionRepository.findById(20L))
                .thenReturn(Optional.of(submission));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reviewService.createReview(10L, 20L, 1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verifyNoInteractions(analysisEngine);
        verify(reviewRepository, never()).save(any());
        verify(findingRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldReturnNotFoundWhenSubmissionBelongsToAnotherProject() {

        CodeSubmission submission = mockSubmissionWithProject(15L);

        when(submissionRepository.findById(20L))
                .thenReturn(Optional.of(submission));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reviewService.createReview(10L, 20L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(analysisEngine);
        verify(reviewRepository, never()).save(any());
    }

    private CodeSubmission mockOwnedSubmission(
            Long projectId,
            Long submissionId,
            Long ownerId) {

        CodeSubmission submission = mock(CodeSubmission.class);
        Project project = mock(Project.class);
        User owner = mock(User.class);

        when(submission.getId()).thenReturn(submissionId);
        when(submission.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(project.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(ownerId);

        return submission;
    }

    private CodeSubmission mockSubmissionWithOwner(
            Long projectId,
            Long ownerId) {

        CodeSubmission submission = mock(CodeSubmission.class);
        Project project = mock(Project.class);
        User owner = mock(User.class);

        when(submission.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(project.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(ownerId);

        return submission;
    }

    private CodeSubmission mockSubmissionWithProject(Long projectId) {

        CodeSubmission submission = mock(CodeSubmission.class);
        Project project = mock(Project.class);

        when(submission.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);

        return submission;
    }
}
