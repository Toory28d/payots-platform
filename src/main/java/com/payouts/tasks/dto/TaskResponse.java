package com.payouts.tasks.dto;

import com.payouts.tasks.entity.Task;

import java.math.BigDecimal;
import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        Long contractId,
        Long contractorId,
        Long companyId,
        BigDecimal amount,
        Instant deadline,
        String status,
        Instant createdAt,
        Instant updatedAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getContractId(),
                task.getContractorId(),
                task.getCompanyId(),
                task.getAmount(),
                task.getDeadline(),
                task.getStatus().name(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
