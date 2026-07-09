package com.payouts.payman.repository;

import com.payouts.payman.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Payment> findByContractorIdOrderByCreatedAtDesc(Long contractorId);

    @Query(value = "SELECT COUNT(*) FROM payments WHERE company_id = :companyId " +
            "AND EXTRACT(YEAR FROM created_at) = :year", nativeQuery = true)
    long countByCompanyIdAndYear(@Param("companyId") Long companyId, @Param("year") int year);
}
