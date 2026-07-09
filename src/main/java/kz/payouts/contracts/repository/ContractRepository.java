package kz.payouts.contracts.repository;

import kz.payouts.contracts.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    List<Contract> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    List<Contract> findByContractorIdOrderByCreatedAtDesc(Long contractorId);

    Optional<Contract> findByIdAndCompanyId(Long id, Long companyId);

    Optional<Contract> findByIdAndContractorId(Long id, Long contractorId);

    @Query(value = """
            SELECT COUNT(*) FROM contracts
            WHERE company_id = :companyId AND EXTRACT(YEAR FROM created_at) = :year
            """, nativeQuery = true)
    long countByCompanyAndYear(@Param("companyId") Long companyId, @Param("year") int year);
}
