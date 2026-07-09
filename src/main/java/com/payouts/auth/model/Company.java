package com.payouts.auth.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "bin", nullable = false, unique = true, length = 12)
    private String bin;

    @Column(nullable = true)
    private String requisites;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "company")
    private List<User> users = new ArrayList<>();

    public Company(String name, String bin, String requisites) {
        this.name = name;
        this.bin = bin;
        this.requisites = requisites;
    }
}
