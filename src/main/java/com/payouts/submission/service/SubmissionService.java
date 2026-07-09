package com.payouts.submission.service;

import com.payouts.submission.dto.ReviewRequest;
import com.payouts.submission.dto.SubmissionCreateRequest;
import com.payouts.submission.dto.UserInfo;
import com.payouts.submission.entity.Submission;
import com.payouts.submission.entity.SubmissionStatus;
import com.payouts.submission.exception.ApiException;
import com.payouts.submission.repository.SubmissionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionService {

    private final SubmissionRepository repository;

    public SubmissionService(SubmissionRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Submission createSubmission(SubmissionCreateRequest data, UserInfo user) {
        if (!"contractor".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only contractors can submit work");
        }

        Submission submission = new Submission();
        submission.setTaskId(data.getTaskId());
        submission.setContractId(data.getContractId());
        submission.setContractorId(user.getId());
        // company_id is unknown at this point without calling tasks-service;
        // we store 0 as sentinel and expect the client to pass it, or
        // use a shared company context. For now we require it indirectly
        // by reading the task — but to keep the service self-contained we
        // derive it from the contractor lookup in future iterations.
        // Here we set company_id=0 and let the admin query filter by contractor.
        submission.setCompanyId(0L);
        submission.setComment(data.getComment());
        submission.setFileUrl(data.getFileUrl());
        submission.setStatus(SubmissionStatus.pending);

        return repository.save(submission);
    }

    @Transactional(readOnly = true)
    public Submission getSubmission(Long submissionId, UserInfo user) {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Submission not found"));

        checkAccess(submission, user);
        return submission;
    }

    @Transactional(readOnly = true)
    public List<Submission> listSubmissions(UserInfo user) {
        if ("admin".equals(user.getRole()) && user.getCompany() != null) {
            return repository.findByCompanyIdOrderByCreatedAtDesc(user.getCompany());
        }
        return repository.findByContractorIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public List<Submission> listByTask(Long taskId, UserInfo user) {
        List<Submission> submissions = repository.findByTaskIdOrderByCreatedAtDesc(taskId);

        if ("contractor".equals(user.getRole())) {
            return submissions.stream()
                    .filter(s -> s.getContractorId().equals(user.getId()))
                    .toList();
        } else if ("admin".equals(user.getRole()) && user.getCompany() != null) {
            return submissions.stream()
                    .filter(s -> s.getCompanyId().equals(user.getCompany()))
                    .toList();
        }
        return submissions;
    }

    @Transactional
    public Submission approve(Long submissionId, ReviewRequest data, UserInfo user) {
        if (!"admin".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admins can approve submissions");
        }

        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Submission not found"));

        if (submission.getStatus() != SubmissionStatus.pending) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Cannot approve a submission with status '" + submission.getStatus() + "'");
        }

        submission.setStatus(SubmissionStatus.approved);
        submission.setReviewComment(data.getReviewComment());
        submission.setReviewedBy(user.getId());
        return repository.save(submission);
    }

    @Transactional
    public Submission reject(Long submissionId, ReviewRequest data, UserInfo user) {
        if (!"admin".equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admins can reject submissions");
        }

        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Submission not found"));

        if (submission.getStatus() != SubmissionStatus.pending
                && submission.getStatus() != SubmissionStatus.approved) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Cannot reject a submission with status '" + submission.getStatus() + "'");
        }

        submission.setStatus(SubmissionStatus.rejected);
        submission.setReviewComment(data.getReviewComment());
        submission.setReviewedBy(user.getId());
        return repository.save(submission);
    }

    private void checkAccess(Submission submission, UserInfo user) {
        if ("admin".equals(user.getRole())) {
            if (!submission.getCompanyId().equals(user.getCompany()) && submission.getCompanyId() != 0L) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Submission not found");
            }
        } else {
            if (!submission.getContractorId().equals(user.getId())) {
                throw new ApiException(HttpStatus.NOT_FOUND, "Submission not found");
            }
        }
    }
}
