package kz.payouts.contracts.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Шаблон договора ГПХ. Плейсхолдеры в bodyTemplate: {{contract_number}}, {{company_name}},
 * {{contractor_name}}, {{amount}}, {{subject}}, {{date}}
 */
@Entity
@Table(name = "contract_templates")
@Getter
@Setter
@NoArgsConstructor
public class ContractTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "body_template", nullable = false, columnDefinition = "text")
    private String bodyTemplate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
