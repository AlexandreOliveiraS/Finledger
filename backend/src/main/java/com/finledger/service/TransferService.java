package com.finledger.service;

import com.finledger.domain.Account;
import com.finledger.domain.LedgerEntry;
import com.finledger.domain.Transfer;
import com.finledger.repo.AccountRepository;
import com.finledger.repo.LedgerEntryRepository;
import com.finledger.repo.TransferRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferService {

    private final AccountRepository accounts;
    private final TransferRepository transfers;
    private final LedgerEntryRepository ledger;

    public TransferService(AccountRepository accounts, TransferRepository transfers, LedgerEntryRepository ledger) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.ledger = ledger;
    }

    @Transactional
    public Transfer execute(UUID debitId, UUID creditId, BigDecimal amount, String currency, String idemKey) {
        if (amount == null || amount.signum() <= 0) throw new Errors.BusinessRule("Amount must be > 0");
        if (debitId.equals(creditId)) throw new Errors.BusinessRule("Debit and credit must differ");

        // Idempotency
        var existing = transfers.findByIdempotencyKey(idemKey);
        if (existing.isPresent()) return existing.get();

        var debit = accounts.findById(debitId).orElseThrow(() -> new Errors.NotFound("Debit account not found"));
        var credit = accounts.findById(creditId).orElseThrow(() -> new Errors.NotFound("Credit account not found"));

        if (!debit.getCurrency().equals(currency) || !credit.getCurrency().equals(currency)) {
            throw new Errors.BusinessRule("Currency mismatch");
        }

        if (debit.getBalance().compareTo(amount) < 0) {
            throw new Errors.BusinessRule("Insufficient funds");
        }

        var t = new Transfer();
        t.setDebitAccountId(debitId);
        t.setCreditAccountId(creditId);
        t.setAmount(amount);
        t.setCurrency(currency);
        t.setStatus(Transfer.Status.PENDING);
        t.setIdempotencyKey(idemKey);
        t = transfers.save(t);

        // Double-entry ledger
        var debitEntry = new LedgerEntry();
        debitEntry.setAccountId(debitId);
        debitEntry.setTransferId(t.getId());
        debitEntry.setDirection(LedgerEntry.Direction.DEBIT);
        debitEntry.setAmount(amount);
        ledger.save(debitEntry);

        var creditEntry = new LedgerEntry();
        creditEntry.setAccountId(creditId);
        creditEntry.setTransferId(t.getId());
        creditEntry.setDirection(LedgerEntry.Direction.CREDIT);
        creditEntry.setAmount(amount);
        ledger.save(creditEntry);

        // Update cached balances (optimistic locking via @Version)
        debit.setBalance(debit.getBalance().subtract(amount));
        credit.setBalance(credit.getBalance().add(amount));

        accounts.save(debit);
        accounts.save(credit);

        t.setStatus(Transfer.Status.COMPLETED);
        return transfers.save(t);
    }
}
