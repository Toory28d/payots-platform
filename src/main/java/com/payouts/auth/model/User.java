package com.payouts.auth.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(nullable = false)
    private String role = "contractor";

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "is_staff", nullable = false)
    private boolean isStaff = false;

    @Column(name = "is_superuser", nullable = false)
    private boolean isSuperuser = false;

    @Column(name = "is_self_employed", nullable = false)
    private boolean isSelfEmployed = false;

    @Column(name = "last_login")
    private OffsetDateTime lastLogin;

    @CreationTimestamp
    @Column(name = "date_joined", updatable = false)
    private OffsetDateTime dateJoined;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;
}
