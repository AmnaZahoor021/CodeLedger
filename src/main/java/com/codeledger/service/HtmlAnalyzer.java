package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import com.codeledger.enums.FindingSeverity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class HtmlAnalyzer implements LanguageAnalyzer {

    private static final Pattern IMAGE_TAG =
            Pattern.compile("<img\\b[^>]*>", Pattern.CASE_INSENSITIVE);

    private static final Pattern ALT_ATTRIBUTE =
            Pattern.compile("\\balt\\s*=", Pattern.CASE_INSENSITIVE);

    private static final Pattern UNSAFE_LINK =
            Pattern.compile(
                    "<a\\b(?=[^>]*\\btarget\\s*=\\s*['\"]_blank['\"])(?![^>]*\\brel\\s*=\\s*['\"][^'\"]*\\bnoopener\\b)[^>]*>",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern INPUT_TAG =
            Pattern.compile("<input\\b[^>]*>", Pattern.CASE_INSENSITIVE);

    private static final Pattern ID_ATTRIBUTE =
            Pattern.compile("\\bid\\s*=\\s*['\"]([^'\"]+)['\"]",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern LABEL_FOR =
            Pattern.compile("<label\\b[^>]*\\bfor\\s*=\\s*['\"]([^'\"]+)['\"]",
                    Pattern.CASE_INSENSITIVE);

    @Override
    public boolean supports(String language) {
        return language != null && language.equalsIgnoreCase("HTML");
    }

    @Override
    public List<AnalysisFinding> analyze(String sourceCode) {

        List<AnalysisFinding> findings = new ArrayList<>();

        if (sourceCode == null || sourceCode.isBlank()) {
            return findings;
        }

        String[] lines = sourceCode.split("\\R");
        String completeSource = sourceCode;

        for (int index = 0; index < lines.length; index++) {

            String line = lines[index];
            int lineNumber = index + 1;

            Matcher imageMatcher = IMAGE_TAG.matcher(line);

            while (imageMatcher.find()) {
                if (!ALT_ATTRIBUTE.matcher(imageMatcher.group()).find()) {
                    findings.add(new AnalysisFinding(
                            "HTML-A11Y-001",
                            "Image missing alt attribute",
                            "An image does not have an alt attribute, which can make its content inaccessible to screen-reader users.",
                            "Add a meaningful alt attribute. Use an empty alt attribute for purely decorative images.",
                            FindingSeverity.MEDIUM,
                            lineNumber
                    ));
                }
            }

            Matcher linkMatcher = UNSAFE_LINK.matcher(line);

            while (linkMatcher.find()) {
                findings.add(new AnalysisFinding(
                        "HTML-SEC-001",
                        "Link missing noopener protection",
                        "A link opens a new browsing context without rel=\"noopener\", potentially exposing the opener window.",
                        "Add rel=\"noopener\" to links that use target=\"_blank\".",
                        FindingSeverity.MEDIUM,
                        lineNumber
                ));
            }

            Matcher inputMatcher = INPUT_TAG.matcher(line);

            while (inputMatcher.find()) {

                String inputTag = inputMatcher.group();

                if (inputTag.matches("(?is).*\\btype\\s*=\\s*['\"]?(hidden|submit|button|reset|image)['\"]?.*")) {
                    continue;
                }

                Matcher idMatcher = ID_ATTRIBUTE.matcher(inputTag);

                if (!idMatcher.find()) {
                    findings.add(new AnalysisFinding(
                            "HTML-A11Y-002",
                            "Form input may lack an accessible label",
                            "A form input has no ID that can be associated with a label element.",
                            "Give the input a unique ID and connect it to a label using the label's for attribute.",
                            FindingSeverity.MEDIUM,
                            lineNumber
                    ));
                    continue;
                }

                String inputId = idMatcher.group(1);

                Matcher labelMatcher = LABEL_FOR.matcher(completeSource);
                boolean hasLabel = false;

                while (labelMatcher.find()) {
                    if (inputId.equals(labelMatcher.group(1))) {
                        hasLabel = true;
                        break;
                    }
                }

                if (!hasLabel) {
                    findings.add(new AnalysisFinding(
                            "HTML-A11Y-002",
                            "Form input may lack an accessible label",
                            "No label with a matching for attribute was found for this input.",
                            "Add a label element whose for attribute matches the input's ID.",
                            FindingSeverity.MEDIUM,
                            lineNumber
                    ));
                }
            }
        }

        return findings;
    }
}
