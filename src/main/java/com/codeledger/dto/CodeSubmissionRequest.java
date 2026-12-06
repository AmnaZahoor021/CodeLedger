package com.codeledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CodeSubmissionRequest {

    @NotBlank(message = "File name is required")
    @Size(max = 255, message = "File name cannot exceed 255 characters")
    private String fileName;

    @NotBlank(message = "Programming language is required")
    @Pattern(
            regexp = "(?i)^(Java|Python|HTML)$",
            message = "Unsupported language. Supported languages are Java, Python and HTML."
    )
    private String language;

    @NotBlank(message = "Source code cannot be empty")
    @Size(max = 100000, message = "Source code cannot exceed 100,000 characters")
    private String sourceCode;

    public String getFileName() {
        return fileName;
    }

    public String getLanguage() {
        return language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }
}
