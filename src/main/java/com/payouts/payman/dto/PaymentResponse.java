package com.payouts.payman.dto;

import com.payouts.payman.entity.Payment;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PaymentResponse(
        Long id,
        String paymentNumber,
        Long contractId,
        Long taskId,
        Long submissionId,
        Long contractorId,
        Long companyId,
        BigDecimal amount,
        String status,
        String notes,
        OffsetDateTime paidAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getPaymentNumber(),
                p.getContractId(),
                p.getTaskId(),
                p.getSubmissionId(),
                p.getContractorId(),
                p.getCompanyId(),
                p.getAmount(),
                p.getStatus().name(),
                p.getNotes(),
                p.getPaidAt(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
