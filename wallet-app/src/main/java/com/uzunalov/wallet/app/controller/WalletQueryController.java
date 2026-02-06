package com.uzunalov.wallet.app.controller;

import com.uzunalov.wallet.query.projection.TransactionHistoryView;
import com.uzunalov.wallet.query.projection.WalletBalanceView;
import com.uzunalov.wallet.query.repository.TransactionHistoryRepository;
import com.uzunalov.wallet.query.repository.WalletBalanceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/queries/wallets")
public class WalletQueryController {
    private final WalletBalanceRepository balanceRepository;
    private final TransactionHistoryRepository historyRepository;

    public WalletQueryController(WalletBalanceRepository balanceRepository, TransactionHistoryRepository historyRepository) {
        this.balanceRepository = balanceRepository;
        this.historyRepository = historyRepository;
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<WalletBalanceView> getBalance(@PathVariable UUID id) {
        return balanceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<TransactionHistoryView>> getHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(historyRepository.findByWalletIdOrderByTimestampDesc(id));
    }
}
