package com.uzunalov.wallet.command.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.uzunalov.wallet.common.domain.Money;
import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;

import java.time.Instant;
import java.util.UUID;

public class MoneyWithdrawnEvent extends BaseEvent {
    private final WalletId walletId;
    private final Money amount;

    @JsonCreator
    public MoneyWithdrawnEvent(
            @JsonProperty("id") UUID id,
            @JsonProperty("timestamp") Instant timestamp,
            @JsonProperty("version") int version,
            @JsonProperty("walletId") WalletId walletId,
            @JsonProperty("amount") Money amount) {
        super(id, timestamp, version);
        this.walletId = walletId;
        this.amount = amount;
    }

    public MoneyWithdrawnEvent(UUID id, int version, WalletId walletId, Money amount) {
        this(id, Instant.now(), version, walletId, amount);
    }

    public WalletId getWalletId() { return walletId; }
    public Money getAmount() { return amount; }
}
