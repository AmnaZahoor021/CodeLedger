package com.codeledger.service;

import com.codeledger.entity.Project;
import com.codeledger.entity.User;
import com.codeledger.repository.CodeSubmissionRepository;
import com.codeledger.repository.ProjectRepository;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CodeSubmissionServiceTests {

    @Mock
    private CodeSubmissionRepository submissionRepository;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private CodeSubmissionService submissionService;

    @Test
    void shouldReturnNotFoundWhenProjectDoesNotExist() {

        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> submissionService.submitCode(99L, 1L, null)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(submissionRepository, never()).save(any());
    }

    @Test
    void shouldReturnEmptyListWhenProjectHasNoSubmissions() {

        User user = mock(User.class);
        Project project = mock(Project.class);

        when(projectRepository.findById(10L))
                .thenReturn(Optional.of(project));

        when(project.getUser()).thenReturn(user);
        when(user.getId()).thenReturn(1L);

        when(submissionRepository.findByProjectId(10L))
                .thenReturn(List.of());

        var submissions = submissionService.getSubmissions(10L, 1L);

        assertNotNull(submissions);
        assertTrue(submissions.isEmpty());

        verify(submissionRepository).findByProjectId(10L);
    }
}
