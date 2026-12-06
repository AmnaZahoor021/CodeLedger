package com.codeledger.dto;

import java.time.LocalDateTime;

public class CodeSubmissionResponse {

    private Long id;
    private String fileName;
    private String language;
    private String sourceCode;
    private Long projectId;
    private LocalDateTime submittedAt;

    public CodeSubmissionResponse(Long id, String fileName,
                                  String language, String sourceCode,
                                  Long projectId, LocalDateTime submittedAt) {
        this.id = id;
        this.fileName = fileName;
        this.language = language;
        this.sourceCode = sourceCode;
        this.projectId = projectId;
        this.submittedAt = submittedAt;
    }

    public Long getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getLanguage() {
        return language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public Long getProjectId() {
        return projectId;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
}
