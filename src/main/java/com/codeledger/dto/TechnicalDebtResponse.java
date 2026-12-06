package com.codeledger.dto;

public record TechnicalDebtResponse(
        Long projectId,
        String projectName,
        int totalSubmissions,
        int reviewedSubmissions,
        int totalFindings,
        int criticalFindings,
        int highFindings,
        int mediumFindings,
        int lowFindings,
        double averageQualityScore,
        double previousAverageQualityScore,
        String trend,
        int debtPoints,
        String debtLevel
) {
}
