package com.codeledger.service;

import com.codeledger.entity.Project;
import com.codeledger.entity.User;
import com.codeledger.repository.ProjectRepository;
import com.codeledger.repository.UserRepository;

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
class ProjectServiceTests {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void shouldReturnNotFoundWhenCreatingProjectForMissingUser() {

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> projectService.createProject(
                        null,
                        99L
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(projectRepository, never()).save(any());
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoProjects() {

        when(projectRepository.findByUserId(1L))
                .thenReturn(List.of());

        var projects = projectService.getAllProjects(1L);

        assertNotNull(projects);
        assertTrue(projects.isEmpty());
    }

    @Test
    void shouldConvertProjectsWhenUserHasProjects() {

        User user = mock(User.class);
        Project project = mock(Project.class);

        when(user.getId()).thenReturn(1L);
        when(project.getUser()).thenReturn(user);
        when(project.getName()).thenReturn("Test Project");
        when(project.getDescription()).thenReturn("Testing project");
        when(project.getId()).thenReturn(10L);

        when(projectRepository.findByUserId(1L))
                .thenReturn(List.of(project));

        var projects = projectService.getAllProjects(1L);

        assertEquals(1, projects.size());

        verify(projectRepository).findByUserId(1L);
    }
}
