package kz.payouts.contracts.controller;

import jakarta.validation.Valid;
import kz.payouts.contracts.dto.CreateContractRequest;
import kz.payouts.contracts.dto.UpdateStatusRequest;
import kz.payouts.contracts.model.Contract;
import kz.payouts.contracts.security.AuthContext;
import kz.payouts.contracts.security.RequireAdmin;
import kz.payouts.contracts.service.ContractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    // POST /api/contracts/  (только admin)
    @RequireAdmin
    @PostMapping("/")
    public ResponseEntity<Contract> create(@Valid @RequestBody CreateContractRequest req) {
        Contract created = contractService.create(AuthContext.require(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/contracts/  (admin видит все контракты компании, contractor — только свои)
    @GetMapping("/")
    public List<Contract> list() {
        return contractService.list(AuthContext.require());
    }

    // GET /api/contracts/{id}/
    @GetMapping("/{id}/")
    public Contract getById(@PathVariable Long id) {
        return contractService.getById(AuthContext.require(), id);
    }

    // PATCH /api/contracts/{id}/sign/  (только назначенный contractor, sent -> signed)
    @PatchMapping("/{id}/sign/")
    public Contract sign(@PathVariable Long id) {
        return contractService.sign(AuthContext.require(), id);
    }

    // PATCH /api/contracts/{id}/status/  (только admin, с проверкой допустимых переходов)
    @RequireAdmin
    @PatchMapping("/{id}/status/")
    public Contract updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest req) {
        return contractService.updateStatus(AuthContext.require(), id, req.status());
    }
}
