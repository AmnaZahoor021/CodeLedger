package com.codeledger.dto;

import com.codeledger.enums.FindingSeverity;

public record CodeReviewFindingResponse(
        Long id,
        String ruleCode,
        String title,
        String description,
        String recommendation,
        FindingSeverity severity,
        Integer lineNumber
) {
}
