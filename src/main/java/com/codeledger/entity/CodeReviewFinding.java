package com.codeledger.entity;

import com.codeledger.enums.FindingSeverity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "code_review_findings")
public class CodeReviewFinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String ruleCode;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 2000)
    private String recommendation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FindingSeverity severity;

    private Integer lineNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private CodeReview review;

    public CodeReviewFinding() {
    }

    public CodeReviewFinding(
            String ruleCode,
            String title,
            String description,
            String recommendation,
            FindingSeverity severity,
            Integer lineNumber,
            CodeReview review) {

        this.ruleCode = ruleCode;
        this.title = title;
        this.description = description;
        this.recommendation = recommendation;
        this.severity = severity;
        this.lineNumber = lineNumber;
        this.review = review;
    }

    public Long getId() {
        return id;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public FindingSeverity getSeverity() {
        return severity;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public CodeReview getReview() {
        return review;
    }
}
