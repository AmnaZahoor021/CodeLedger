package com.codeledger.repository;

import com.codeledger.entity.CodeSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeSubmissionRepository
        extends JpaRepository<CodeSubmission, Long> {

    List<CodeSubmission> findByProjectId(Long projectId);

}
