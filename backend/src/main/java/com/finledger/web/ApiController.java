package com.finledger.web;

import com.finledger.domain.Account;
import com.finledger.domain.Transfer;
import com.finledger.repo.AccountRepository;
import com.finledger.repo.TransferRepository;
import com.finledger.service.Errors;
import com.finledger.service.TransferService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Validated
@SecurityRequirement(name = "bearerAuth") // opcional (deixa claro no Swagger)
public class ApiController {

    private final AccountRepository accounts;
    private final TransferRepository transfers;
    private final TransferService transferService;

    public ApiController(AccountRepository accounts, TransferRepository transfers, TransferService transferService) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.transferService = transferService;
    }

    // ===== DTOs =====
    public record CreateAccountRequest(
            @NotBlank String ownerName,
            @Pattern(regexp = "^[A-Z]{3}$") @NotBlank String currency,
            @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal initialBalance
    ) {}

    public record AccountResponse(UUID id, String ownerName, String currency, BigDecimal balance) {}

    public record TransferRequest(
            @NotNull UUID debitAccountId,
            @NotNull UUID creditAccountId,
            @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal amount,
            @Pattern(regexp = "^[A-Z]{3}$") @NotBlank String currency
    ) {}

    public record TransferResponse(UUID id, String status) {}

    // ===== Accounts =====
    @PostMapping("/accounts")
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest req) {
        var a = new Account();
        a.setOwnerName(req.ownerName());
        a.setCurrency(req.currency());
        a.setBalance(req.initialBalance());
        a = accounts.save(a);
        return new AccountResponse(a.getId(), a.getOwnerName(), a.getCurrency(), a.getBalance());
    }

    // Listar todas (ajuda a ver IDs válidos)
    @GetMapping("/accounts")
    public List<Account> listAccounts() {
        return accounts.findAll();
    }

    @GetMapping("/accounts/{id}")
    public AccountResponse getAccount(@PathVariable UUID id) {
        var a = accounts.findById(id).orElseThrow(() -> new Errors.NotFound("Account not found"));
        return new AccountResponse(a.getId(), a.getOwnerName(), a.getCurrency(), a.getBalance());
    }

    // ===== Transfers =====
    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> transfer(
            @RequestHeader(name = "Idempotency-Key") String idemKey,
            @Valid @RequestBody TransferRequest req
    ) {
        var t = transferService.execute(req.debitAccountId(), req.creditAccountId(), req.amount(), req.currency(), idemKey);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header(HttpHeaders.LOCATION, "/api/transfers/" + t.getId())
                .body(new TransferResponse(t.getId(), t.getStatus().name()));
    }

    @GetMapping("/transfers/{id}")
    public Transfer getTransfer(@PathVariable UUID id) {
        return transfers.findById(id).orElseThrow(() -> new Errors.NotFound("Transfer not found"));
    }

    // ===== Error handling =====
    @ExceptionHandler(Errors.NotFound.class)
    public ResponseEntity<Map<String, String>> notFound(Errors.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(Errors.BusinessRule.class)
    public ResponseEntity<Map<String, String>> business(Errors.BusinessRule e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(Errors.Conflict.class)
    public ResponseEntity<Map<String, String>> conflict(Errors.Conflict e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
    }
}
