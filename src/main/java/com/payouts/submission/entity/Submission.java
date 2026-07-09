package com.payouts.submission.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "submissions", indexes = {
        @Index(name = "ix_submissions_task_id", columnList = "task_id"),
        @Index(name = "ix_submissions_contract_id", columnList = "contract_id"),
        @Index(name = "ix_submissions_contractor_id", columnList = "contractor_id"),
        @Index(name = "ix_submissions_company_id", columnList = "company_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "contract_id", nullable = false)
    private Long contractId;

    @Column(name = "contractor_id", nullable = false)
    private Long contractorId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "file_url", length = 512)
    private String fileUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status = SubmissionStatus.pending;

    @Column(name = "review_comment", columnDefinition = "TEXT")
    private String reviewComment;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.companyId == null) {
            this.companyId = 0L;
        }
        if (this.status == null) {
            this.status = SubmissionStatus.pending;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
