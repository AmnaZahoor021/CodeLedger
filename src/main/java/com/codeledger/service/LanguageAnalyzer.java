package com.codeledger.service;

import com.codeledger.dto.AnalysisFinding;
import java.util.List;

public interface LanguageAnalyzer {

    boolean supports(String language);

    List<AnalysisFinding> analyze(String sourceCode);
}
