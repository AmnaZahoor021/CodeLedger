package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CodeAnalysisEngine {

    private final List<LanguageAnalyzer> analyzers;

    public CodeAnalysisEngine(List<LanguageAnalyzer> analyzers) {
        this.analyzers = List.copyOf(analyzers);
    }

    public List<AnalysisFinding> analyze(String language, String sourceCode) {

        if (language == null || language.isBlank()) {
            throw new IllegalArgumentException("Programming language is required.");
        }

        LanguageAnalyzer analyzer = analyzers.stream()
                .filter(candidate -> candidate.supports(language.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported language. Supported languages are Java, Python and HTML."
                ));

        return analyzer.analyze(sourceCode);
    }
}
