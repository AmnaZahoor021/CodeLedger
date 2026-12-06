package com.codeledger.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CodeReviewResponse(
        Long id,
        Long submissionId,
        Integer qualityScore,
        String summary,
        LocalDateTime createdAt,
        List<CodeReviewFindingResponse> findings
) {
}
