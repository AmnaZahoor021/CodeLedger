package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import com.codeledger.enums.FindingSeverity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CodeAnalysisEngineTests {

    private final JavaAnalyzer javaAnalyzer = new JavaAnalyzer();
    private final PythonAnalyzer pythonAnalyzer = new PythonAnalyzer();
    private final HtmlAnalyzer htmlAnalyzer = new HtmlAnalyzer();

    @Test
    void javaAnalyzerDetectsSecurityAndQualityIssues() {

        String sourceCode = """
                Runtime.getRuntime().exec(command);
                String password = "secret123";
                try {
                    performOperation();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                """;

        List<AnalysisFinding> findings =
                javaAnalyzer.analyze(sourceCode);

        assertEquals(3, findings.size());

        assertEquals("JAVA-SEC-001", findings.get(0).ruleCode());
        assertEquals(FindingSeverity.CRITICAL, findings.get(0).severity());

        assertEquals("JAVA-SEC-002", findings.get(1).ruleCode());
        assertEquals(FindingSeverity.HIGH, findings.get(1).severity());

        assertEquals("JAVA-QUAL-001", findings.get(2).ruleCode());
        assertEquals(FindingSeverity.MEDIUM, findings.get(2).severity());
    }

    @Test
    void pythonAnalyzerDetectsSecurityIssues() {

        String sourceCode = """
                result = eval(user_input)
                password = "secret123"
                subprocess.run(command, shell=True)
                """;

        List<AnalysisFinding> findings =
                pythonAnalyzer.analyze(sourceCode);

        assertEquals(3, findings.size());

        assertEquals("PY-SEC-001", findings.get(0).ruleCode());
        assertEquals(FindingSeverity.CRITICAL, findings.get(0).severity());

        assertEquals("PY-SEC-002", findings.get(1).ruleCode());
        assertEquals(FindingSeverity.HIGH, findings.get(1).severity());

        assertEquals("PY-SEC-003", findings.get(2).ruleCode());
        assertEquals(FindingSeverity.HIGH, findings.get(2).severity());
    }

    @Test
    void htmlAnalyzerDetectsAccessibilityAndSecurityIssues() {

        String sourceCode = """
                <img src="photo.png">
                <a href="https://example.com" target="_blank">Visit</a>
                <input id="email" type="text">
                """;

        List<AnalysisFinding> findings =
                htmlAnalyzer.analyze(sourceCode);

        assertEquals(3, findings.size());

        assertEquals("HTML-A11Y-001", findings.get(0).ruleCode());
        assertEquals("HTML-SEC-001", findings.get(1).ruleCode());
        assertEquals("HTML-A11Y-002", findings.get(2).ruleCode());
    }

    @Test
    void htmlAnalyzerAcceptsImagesWithAltAndSafeLinks() {

        String sourceCode = """
                <img src="photo.png" alt="A photograph">
                <a href="https://example.com"
                   target="_blank" rel="noopener">Visit</a>
                """;

        List<AnalysisFinding> findings =
                htmlAnalyzer.analyze(sourceCode);

        assertTrue(findings.isEmpty());
    }

    @Test
    void htmlAnalyzerDetectsInputWithoutId() {

        String sourceCode = """
                <input type="text">
                """;

        List<AnalysisFinding> findings =
                htmlAnalyzer.analyze(sourceCode);

        assertEquals(1, findings.size());
        assertEquals("HTML-A11Y-002", findings.get(0).ruleCode());
        assertEquals(1, findings.get(0).lineNumber());
    }

    @Test
    void htmlAnalyzerAcceptsInputWithMatchingLabel() {

        String sourceCode = """
                <label for="email">Email address</label>
                <input id="email" type="text">
                """;

        List<AnalysisFinding> findings =
                htmlAnalyzer.analyze(sourceCode);

        assertTrue(findings.isEmpty());
    }

    @Test
    void htmlAnalyzerDetectsInputWithMismatchedLabel() {

        String sourceCode = """
                <label for="username">Username</label>
                <input id="email" type="text">
                """;

        List<AnalysisFinding> findings =
                htmlAnalyzer.analyze(sourceCode);

        assertEquals(1, findings.size());
        assertEquals("HTML-A11Y-002", findings.get(0).ruleCode());
    }

    @Test
    void htmlAnalyzerIgnoresNonLabelableInputTypes() {

        String sourceCode = """
                <input type="hidden">
                <input type="submit">
                <input type="button">
                <input type="reset">
                <input type="image">
                """;

        List<AnalysisFinding> findings =
                htmlAnalyzer.analyze(sourceCode);

        assertTrue(findings.isEmpty());
    }

    @Test
    void analyzersReturnNoFindingsForCleanSource() {

        assertTrue(javaAnalyzer.analyze(
                "public class Example { int number = 10; }"
        ).isEmpty());

        assertTrue(pythonAnalyzer.analyze(
                "number = 10\nprint(number)"
        ).isEmpty());

        assertTrue(htmlAnalyzer.analyze(
                "<img src=\"photo.png\" alt=\"A photo\">"
        ).isEmpty());
    }

    @Test
    void analyzersHandleEmptySource() {

        assertTrue(javaAnalyzer.analyze("").isEmpty());
        assertTrue(pythonAnalyzer.analyze(" ").isEmpty());
        assertTrue(htmlAnalyzer.analyze(null).isEmpty());
        assertTrue(htmlAnalyzer.analyze(" ").isEmpty());
    }

    @Test
    void languageSupportIsCaseInsensitive() {

        assertTrue(javaAnalyzer.supports("java"));
        assertTrue(pythonAnalyzer.supports("PYTHON"));
        assertTrue(htmlAnalyzer.supports("Html"));

        assertFalse(javaAnalyzer.supports("JavaScript"));
        assertFalse(pythonAnalyzer.supports("JavaScript"));
        assertFalse(htmlAnalyzer.supports("JavaScript"));

        assertFalse(javaAnalyzer.supports(null));
        assertFalse(pythonAnalyzer.supports(null));
        assertFalse(htmlAnalyzer.supports(null));
    }

    @Test
    void analysisEngineRejectsUnsupportedLanguage() {

        CodeAnalysisEngine engine = new CodeAnalysisEngine(
                List.of(javaAnalyzer, pythonAnalyzer, htmlAnalyzer)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> engine.analyze("JavaScript", "console.log('test');")
        );
    }
}
