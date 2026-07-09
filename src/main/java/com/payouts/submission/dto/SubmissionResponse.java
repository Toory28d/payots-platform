package com.payouts.submission.dto;

import com.payouts.submission.entity.Submission;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class SubmissionResponse {
    Long id;
    Long taskId;
    Long contractId;
    Long contractorId;
    Long companyId;
    String comment;
    String fileUrl;
    String status;
    String reviewComment;
    Long reviewedBy;
    Instant createdAt;
    Instant updatedAt;

    public static SubmissionResponse from(Submission s) {
        return SubmissionResponse.builder()
                .id(s.getId())
                .taskId(s.getTaskId())
                .contractId(s.getContractId())
                .contractorId(s.getContractorId())
                .companyId(s.getCompanyId())
                .comment(s.getComment())
                .fileUrl(s.getFileUrl())
                .status(s.getStatus().name())
                .reviewComment(s.getReviewComment())
                .reviewedBy(s.getReviewedBy())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
