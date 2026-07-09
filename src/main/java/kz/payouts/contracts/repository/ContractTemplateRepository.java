package kz.payouts.contracts.repository;

import kz.payouts.contracts.model.ContractTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContractTemplateRepository extends JpaRepository<ContractTemplate, Long> {

    List<ContractTemplate> findByCompanyId(Long companyId);

    Optional<ContractTemplate> findByIdAndCompanyId(Long id, Long companyId);
}
