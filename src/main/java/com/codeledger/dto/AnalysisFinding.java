package com.codeledger.dto;

import com.codeledger.enums.FindingSeverity;

public record AnalysisFinding(
        String ruleCode,
        String title,
        String description,
        String recommendation,
        FindingSeverity severity,
        Integer lineNumber
) {
}
