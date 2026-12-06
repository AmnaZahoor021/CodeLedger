package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import com.codeledger.enums.FindingSeverity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class JavaAnalyzer implements LanguageAnalyzer {

    private static final Pattern COMMAND_EXECUTION =
            Pattern.compile("Runtime\\s*\\.\\s*getRuntime\\s*\\(\\s*\\)\\s*\\.\\s*exec\\s*\\(");

    private static final Pattern HARDCODED_SECRET =
            Pattern.compile(
                    "\\b(password|secret|api[_-]?key|token)\\b\\s*=\\s*\"[^\"]+\"",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern BROAD_EXCEPTION =
            Pattern.compile("catch\\s*\\(\\s*Exception\\b");

    @Override
    public boolean supports(String language) {
        return language != null && language.equalsIgnoreCase("Java");
    }

    @Override
    public List<AnalysisFinding> analyze(String sourceCode) {

        List<AnalysisFinding> findings = new ArrayList<>();

        if (sourceCode == null || sourceCode.isBlank()) {
            return findings;
        }

        String[] lines = sourceCode.split("\\R");

        for (int index = 0; index < lines.length; index++) {

            String line = lines[index];
            int lineNumber = index + 1;

            if (COMMAND_EXECUTION.matcher(line).find()) {
                findings.add(new AnalysisFinding(
                        "JAVA-SEC-001",
                        "Potentially dangerous command execution",
                        "Runtime.exec() can execute operating-system commands and may introduce command-injection risks.",
                        "Avoid direct command execution where possible. If required, validate inputs strictly and use safe process APIs.",
                        FindingSeverity.CRITICAL,
                        lineNumber
                ));
            }

            if (HARDCODED_SECRET.matcher(line).find()) {
                findings.add(new AnalysisFinding(
                        "JAVA-SEC-002",
                        "Possible hardcoded secret",
                        "A password, token, API key or secret appears to be assigned directly in source code.",
                        "Store secrets in environment variables or a secure secrets manager instead of source code.",
                        FindingSeverity.HIGH,
                        lineNumber
                ));
            }

            if (BROAD_EXCEPTION.matcher(line).find()) {
                findings.add(new AnalysisFinding(
                        "JAVA-QUAL-001",
                        "Overly broad exception handling",
                        "Catching the general Exception type can hide specific errors and make debugging difficult.",
                        "Catch specific exception types and handle each expected failure appropriately.",
                        FindingSeverity.MEDIUM,
                        lineNumber
                ));
            }
        }

        return findings;
    }
}
