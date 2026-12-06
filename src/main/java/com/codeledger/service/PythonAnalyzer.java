package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import com.codeledger.enums.FindingSeverity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class PythonAnalyzer implements LanguageAnalyzer {

    private static final Pattern DYNAMIC_EXECUTION =
            Pattern.compile("\\b(eval|exec)\\s*\\(");

    private static final Pattern HARDCODED_SECRET =
            Pattern.compile(
                    "\\b(password|secret|api[_-]?key|token)\\b\\s*=\\s*['\"][^'\"]+['\"]",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern UNSAFE_SUBPROCESS =
            Pattern.compile("\\bshell\\s*=\\s*True\\b");

    @Override
    public boolean supports(String language) {
        return language != null && language.equalsIgnoreCase("Python");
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

            if (DYNAMIC_EXECUTION.matcher(line).find()) {
                findings.add(new AnalysisFinding(
                        "PY-SEC-001",
                        "Potentially unsafe dynamic execution",
                        "eval() and exec() can execute dynamically supplied code and may allow arbitrary code execution.",
                        "Avoid eval() and exec() for untrusted input. Use safer alternatives such as explicit parsing.",
                        FindingSeverity.CRITICAL,
                        lineNumber
                ));
            }

            if (HARDCODED_SECRET.matcher(line).find()) {
                findings.add(new AnalysisFinding(
                        "PY-SEC-002",
                        "Possible hardcoded secret",
                        "A password, token, API key or secret appears to be assigned directly in source code.",
                        "Use environment variables or a secure secrets manager to store sensitive values.",
                        FindingSeverity.HIGH,
                        lineNumber
                ));
            }

            if (UNSAFE_SUBPROCESS.matcher(line).find()) {
                findings.add(new AnalysisFinding(
                        "PY-SEC-003",
                        "Potentially unsafe subprocess configuration",
                        "Using shell=True can introduce command-injection risks when command arguments contain untrusted input.",
                        "Prefer subprocess calls with an argument list and shell=False. Validate any external input.",
                        FindingSeverity.HIGH,
                        lineNumber
                ));
            }
        }

        return findings;
    }
}
