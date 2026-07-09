package kz.payouts.contracts.service;

import kz.payouts.contracts.dto.CreateTemplateRequest;
import kz.payouts.contracts.exception.ApiException;
import kz.payouts.contracts.model.ContractTemplate;
import kz.payouts.contracts.repository.ContractTemplateRepository;
import kz.payouts.contracts.security.UserInfo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContractTemplateService {

    private final ContractTemplateRepository templateRepository;

    public ContractTemplateService(ContractTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @Transactional
    public ContractTemplate create(UserInfo user, CreateTemplateRequest req) {
        requireCompany(user);

        ContractTemplate tpl = new ContractTemplate();
        tpl.setName(req.name());
        tpl.setBodyTemplate(req.bodyTemplate());
        tpl.setCompanyId(user.companyId());

        return templateRepository.save(tpl);
    }

    @Transactional(readOnly = true)
    public List<ContractTemplate> list(UserInfo user) {
        requireCompany(user);
        return templateRepository.findByCompanyId(user.companyId());
    }

    @Transactional(readOnly = true)
    public ContractTemplate getById(UserInfo user, Long id) {
        requireCompany(user);
        return templateRepository.findByIdAndCompanyId(id, user.companyId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Template not found"));
    }

    private void requireCompany(UserInfo user) {
        if (user.companyId() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
    }
}
