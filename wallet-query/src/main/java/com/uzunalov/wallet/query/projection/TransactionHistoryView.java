package com.uzunalov.wallet.query.projection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "transaction_history_view")
public class TransactionHistoryView {
    @Id
    private UUID transactionId;
    private UUID walletId;
    private String type; // DEPOSIT, WITHDRAWAL, OPEN
    private BigDecimal amount;
    private String currency;
    private Instant timestamp;
}
