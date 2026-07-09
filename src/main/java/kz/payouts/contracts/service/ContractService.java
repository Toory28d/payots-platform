package kz.payouts.contracts.service;

import kz.payouts.contracts.dto.CreateContractRequest;
import kz.payouts.contracts.exception.ApiException;
import kz.payouts.contracts.model.Contract;
import kz.payouts.contracts.model.ContractStatus;
import kz.payouts.contracts.repository.ContractRepository;
import kz.payouts.contracts.repository.ContractTemplateRepository;
import kz.payouts.contracts.security.UserInfo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class ContractService {

    private final ContractRepository contractRepository;
    private final ContractTemplateRepository templateRepository;

    public ContractService(ContractRepository contractRepository, ContractTemplateRepository templateRepository) {
        this.contractRepository = contractRepository;
        this.templateRepository = templateRepository;
    }

    @Transactional
    public Contract create(UserInfo user, CreateContractRequest req) {
        if (user.companyId() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        if (req.templateId() != null) {
            templateRepository.findByIdAndCompanyId(req.templateId(), user.companyId())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                            "Template not found or doesn't belong to your company"));
        }

        Contract contract = new Contract();
        contract.setContractNumber(generateContractNumber(user.companyId()));
        contract.setSubject(req.subject());
        contract.setAmount(req.amount());
        contract.setStatus(ContractStatus.DRAFT);
        contract.setCompanyId(user.companyId());
        contract.setContractorId(req.contractorId());
        contract.setTemplateId(req.templateId());

        return contractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public List<Contract> list(UserInfo user) {
        if (user.isAdmin() && user.companyId() != null) {
            return contractRepository.findByCompanyIdOrderByCreatedAtDesc(user.companyId());
        }
        return contractRepository.findByContractorIdOrderByCreatedAtDesc(user.id());
    }

    @Transactional(readOnly = true)
    public Contract getById(UserInfo user, Long id) {
        if (user.isAdmin() && user.companyId() != null) {
            return contractRepository.findByIdAndCompanyId(id, user.companyId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contract not found"));
        }
        return contractRepository.findByIdAndContractorId(id, user.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contract not found"));
    }

    @Transactional
    public Contract sign(UserInfo user, Long id) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contract not found"));

        if (!contract.getContractorId().equals(user.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the assigned contractor can sign this contract");
        }

        if (contract.getStatus() != ContractStatus.SENT) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Cannot sign contract with status '" + contract.getStatus().getValue()
                            + "'. Contract must be in 'sent' status");
        }

        contract.setStatus(ContractStatus.SIGNED);
        contract.setSignedAt(Instant.now());
        return contractRepository.save(contract);
    }

    @Transactional
    public Contract updateStatus(UserInfo user, Long id, String rawStatus) {
        if (user.companyId() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }

        ContractStatus newStatus;
        try {
            newStatus = ContractStatus.fromValue(rawStatus);
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status: " + rawStatus);
        }

        Contract contract = contractRepository.findByIdAndCompanyId(id, user.companyId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Contract not found"));

        if (!contract.getStatus().canTransitionTo(newStatus)) {
            String allowed = contract.getStatus().allowedNext().stream()
                    .map(ContractStatus::getValue)
                    .toList().toString();
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Cannot transition from '" + contract.getStatus().getValue() + "' to '" + newStatus.getValue()
                            + "'. Allowed: " + allowed);
        }

        contract.setStatus(newStatus);
        if (newStatus == ContractStatus.SIGNED && contract.getSignedAt() == null) {
            contract.setSignedAt(Instant.now());
        }

        return contractRepository.save(contract);
    }

    private String generateContractNumber(Long companyId) {
        int year = Instant.now().atZone(ZoneOffset.UTC).getYear();
        long count = contractRepository.countByCompanyAndYear(companyId, year);
        return "CMP%d-%d-%04d".formatted(companyId, year, count + 1);
    }
}
