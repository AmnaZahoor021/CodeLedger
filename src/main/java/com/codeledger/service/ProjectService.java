package com.codeledger.service;

import com.codeledger.dto.ProjectRequest;
import com.codeledger.dto.ProjectResponse;
import com.codeledger.entity.Project;
import com.codeledger.entity.User;
import com.codeledger.repository.ProjectRepository;
import com.codeledger.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public ProjectResponse createProject(ProjectRequest request, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Project project = new Project(
                request.getName(),
                request.getDescription(),
                user
        );

        Project savedProject = projectRepository.save(project);

        return convertToResponse(savedProject);
    }

    public List<ProjectResponse> getAllProjects(Long userId) {

        return projectRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public ProjectResponse getProjectById(Long projectId, Long userId) {

        Project project = findUserProject(projectId, userId);

        return convertToResponse(project);
    }

    public ProjectResponse updateProject(Long projectId,
                                          Long userId,
                                          ProjectRequest request) {

        Project project = findUserProject(projectId, userId);

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        Project updatedProject = projectRepository.save(project);

        return convertToResponse(updatedProject);
    }

    @Transactional
    public void deleteProject(Long projectId, Long userId) {

        Project project = findUserProject(projectId, userId);

        projectRepository.delete(project);
    }

    private Project findUserProject(Long projectId, Long userId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        if (!project.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot access this project");
        }

        return project;
    }

    private ProjectResponse convertToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getUser().getId(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
