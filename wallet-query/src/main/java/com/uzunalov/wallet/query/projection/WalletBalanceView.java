package com.uzunalov.wallet.query.projection;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "wallet_balance_view")
public class WalletBalanceView {
    @Id
    private UUID walletId;
    private String owner;
    private BigDecimal balance;
    private String currency;
    private boolean frozen;
}
