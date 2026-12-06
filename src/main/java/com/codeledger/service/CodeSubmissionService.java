package com.codeledger.service;

import com.codeledger.dto.CodeSubmissionRequest;
import com.codeledger.dto.CodeSubmissionResponse;
import com.codeledger.entity.CodeSubmission;
import com.codeledger.entity.Project;
import com.codeledger.repository.CodeSubmissionRepository;
import com.codeledger.repository.ProjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CodeSubmissionService {

    private final CodeSubmissionRepository submissionRepository;
    private final ProjectRepository projectRepository;

    public CodeSubmissionService(
            CodeSubmissionRepository submissionRepository,
            ProjectRepository projectRepository) {

        this.submissionRepository = submissionRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public CodeSubmissionResponse submitCode(
            Long projectId,
            Long userId,
            CodeSubmissionRequest request) {

        Project project = findUserProject(projectId, userId);

        CodeSubmission submission = new CodeSubmission(
                request.getFileName(),
                request.getLanguage(),
                request.getSourceCode(),
                project
        );

        CodeSubmission savedSubmission =
                submissionRepository.save(submission);

        return convertToResponse(savedSubmission);
    }

    @Transactional(readOnly = true)
    public List<CodeSubmissionResponse> getSubmissions(
            Long projectId,
            Long userId) {

        findUserProject(projectId, userId);

        return submissionRepository.findByProjectId(projectId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private Project findUserProject(Long projectId, Long userId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        if (!project.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this project");
        }

        return project;
    }

    private CodeSubmissionResponse convertToResponse(
            CodeSubmission submission) {

        return new CodeSubmissionResponse(
                submission.getId(),
                submission.getFileName(),
                submission.getLanguage(),
                submission.getSourceCode(),
                submission.getProject().getId(),
                submission.getSubmittedAt()
        );
    }
}
