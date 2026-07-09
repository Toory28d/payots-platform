package kz.payouts.contracts.controller;

import jakarta.validation.Valid;
import kz.payouts.contracts.dto.CreateTemplateRequest;
import kz.payouts.contracts.model.ContractTemplate;
import kz.payouts.contracts.security.AuthContext;
import kz.payouts.contracts.security.RequireAdmin;
import kz.payouts.contracts.service.ContractTemplateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Аналог router.go: группа /api/contracts/templates, целиком под adminMW.
 */
@RestController
@RequestMapping("/api/contracts/templates")
@RequireAdmin
public class ContractTemplateController {

    private final ContractTemplateService templateService;

    public ContractTemplateController(ContractTemplateService templateService) {
        this.templateService = templateService;
    }

    // POST /api/contracts/templates/
    @PostMapping("/")
    public ResponseEntity<ContractTemplate> create(@Valid @RequestBody CreateTemplateRequest req) {
        ContractTemplate created = templateService.create(AuthContext.require(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/contracts/templates/
    @GetMapping("/")
    public List<ContractTemplate> list() {
        return templateService.list(AuthContext.require());
    }

    // GET /api/contracts/templates/{id}/
    @GetMapping("/{id}/")
    public ContractTemplate getById(@PathVariable Long id) {
        return templateService.getById(AuthContext.require(), id);
    }
}
