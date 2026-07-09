package com.payouts.submission.repository;

import com.payouts.submission.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Submission> findByContractorIdOrderByCreatedAtDesc(Long contractorId);

    List<Submission> findByTaskIdOrderByCreatedAtDesc(Long taskId);
}
