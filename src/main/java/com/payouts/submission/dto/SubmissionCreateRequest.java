package com.payouts.submission.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SubmissionCreateRequest {

    @NotNull
    @Positive
    private Long taskId;

    @NotNull
    @Positive
    private Long contractId;

    private String comment;

    private String fileUrl;
}
