package com.codeledger.controller;

import com.codeledger.dto.ProjectRequest;
import com.codeledger.dto.ProjectResponse;
import com.codeledger.entity.User;
import com.codeledger.repository.UserRepository;
import com.codeledger.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final UserRepository userRepository;

    public ProjectController(
            ProjectService projectService,
            UserRepository userRepository) {

        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    private Long getAuthenticatedUserId(UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                ));

        return user.getId();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return projectService.createProject(request, userId);
    }

    @GetMapping
    public List<ProjectResponse> getAllProjects(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return projectService.getAllProjects(userId);
    }

    @GetMapping("/{projectId}")
    public ProjectResponse getProjectById(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return projectService.getProjectById(projectId, userId);
    }

    @PutMapping("/{projectId}")
    public ProjectResponse updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return projectService.updateProject(projectId, userId, request);
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        projectService.deleteProject(projectId, userId);
    }
}
