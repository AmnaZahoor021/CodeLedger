package com.codeledger.controller;

import com.codeledger.dto.CodeSubmissionRequest;
import com.codeledger.dto.CodeSubmissionResponse;
import com.codeledger.entity.User;
import com.codeledger.repository.UserRepository;
import com.codeledger.service.CodeSubmissionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/submissions")
public class CodeSubmissionController {

    private final CodeSubmissionService submissionService;
    private final UserRepository userRepository;

    public CodeSubmissionController(
            CodeSubmissionService submissionService,
            UserRepository userRepository) {

        this.submissionService = submissionService;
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
    public CodeSubmissionResponse submitCode(
            @PathVariable Long projectId,
            @Valid @RequestBody CodeSubmissionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return submissionService.submitCode(projectId, userId, request);
    }

    @GetMapping
    public List<CodeSubmissionResponse> getSubmissions(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return submissionService.getSubmissions(projectId, userId);
    }
}
