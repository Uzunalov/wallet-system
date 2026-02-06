package com.uzunalov.wallet.command.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.uzunalov.wallet.common.domain.Money;
import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;

import java.time.Instant;
import java.util.UUID;

public class WalletOpenedEvent extends BaseEvent {
    private final WalletId walletId;
    private final String owner;
    private final Money initialBalance;

    @JsonCreator
    public WalletOpenedEvent(
            @JsonProperty("id") UUID id,
            @JsonProperty("timestamp") Instant timestamp,
            @JsonProperty("version") int version,
            @JsonProperty("walletId") WalletId walletId,
            @JsonProperty("owner") String owner,
            @JsonProperty("initialBalance") Money initialBalance) {
        super(id, timestamp, version);
        this.walletId = walletId;
        this.owner = owner;
        this.initialBalance = initialBalance;
    }

    public WalletOpenedEvent(UUID id, int version, WalletId walletId, String owner, Money initialBalance) {
        this(id, Instant.now(), version, walletId, owner, initialBalance);
    }

    public WalletId getWalletId() { return walletId; }
    public String getOwner() { return owner; }
    public Money getInitialBalance() { return initialBalance; }
}
