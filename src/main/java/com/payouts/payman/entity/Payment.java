package com.payouts.payman.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_number", unique = true, nullable = false, length = 50)
    private String paymentNumber;

    @Column(name = "contract_id", nullable = false)
    private Long contractId;

    @Column(name = "task_id")
    private Long taskId;

    @Column(name = "submission_id")
    private Long submissionId;

    @Column(name = "contractor_id", nullable = false)
    private Long contractorId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.pending;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "paid_at")
    private OffsetDateTime paidAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    public boolean canTransitionTo(PaymentStatus next) {
        return this.status.canTransitionTo(next);
    }
}
