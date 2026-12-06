package com.codeledger.controller;

import com.codeledger.dto.TechnicalDebtResponse;
import com.codeledger.entity.User;
import com.codeledger.repository.UserRepository;
import com.codeledger.service.TechnicalDebtService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/projects/{projectId}/technical-debt")
public class TechnicalDebtController {

    private final TechnicalDebtService technicalDebtService;
    private final UserRepository userRepository;

    public TechnicalDebtController(
            TechnicalDebtService technicalDebtService,
            UserRepository userRepository) {

        this.technicalDebtService = technicalDebtService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public TechnicalDebtResponse getTechnicalDebt(
            @PathVariable Long projectId,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"
                ));

        return technicalDebtService.getProjectTechnicalDebt(
                projectId,
                user.getId()
        );
    }
}
