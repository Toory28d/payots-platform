package com.payouts.tasks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tasks", indexes = {
        @Index(name = "ix_tasks_contract_id", columnList = "contract_id"),
        @Index(name = "ix_tasks_contractor_id", columnList = "contractor_id"),
        @Index(name = "ix_tasks_company_id", columnList = "company_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "contract_id", nullable = false)
    private Long contractId;

    @Column(name = "contractor_id", nullable = false)
    private Long contractorId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private Instant deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.open;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public boolean canTransitionTo(TaskStatus next) {
        return this.status.canTransitionTo(next);
    }
}
