package com.codeledger.controller;

import com.codeledger.dto.CodeReviewResponse;
import com.codeledger.entity.User;
import com.codeledger.repository.UserRepository;
import com.codeledger.service.CodeReviewService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/submissions/{submissionId}/reviews")
public class CodeReviewController {

    private final CodeReviewService reviewService;
    private final UserRepository userRepository;

    public CodeReviewController(
            CodeReviewService reviewService,
            UserRepository userRepository) {

        this.reviewService = reviewService;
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
    public CodeReviewResponse createReview(
            @PathVariable Long projectId,
            @PathVariable Long submissionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return reviewService.createReview(
                projectId, submissionId, userId);
    }

    @GetMapping
    public List<CodeReviewResponse> getReviews(
            @PathVariable Long projectId,
            @PathVariable Long submissionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return reviewService.getReviews(
                projectId, submissionId, userId);
    }

    @GetMapping("/{reviewId}")
    public CodeReviewResponse getReview(
            @PathVariable Long projectId,
            @PathVariable Long submissionId,
            @PathVariable Long reviewId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return reviewService.getReview(
                projectId, submissionId, reviewId, userId);
    }
}
