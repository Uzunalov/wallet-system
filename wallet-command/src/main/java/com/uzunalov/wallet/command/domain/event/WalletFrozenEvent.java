package com.uzunalov.wallet.command.domain.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;

import java.time.Instant;
import java.util.UUID;

public class WalletFrozenEvent extends BaseEvent {
    private final WalletId walletId;
    private final String reason;

    @JsonCreator
    public WalletFrozenEvent(
            @JsonProperty("id") UUID id,
            @JsonProperty("timestamp") Instant timestamp,
            @JsonProperty("version") int version,
            @JsonProperty("walletId") WalletId walletId,
            @JsonProperty("reason") String reason) {
        super(id, timestamp, version);
        this.walletId = walletId;
        this.reason = reason;
    }

    public WalletFrozenEvent(UUID id, int version, WalletId walletId, String reason) {
        this(id, Instant.now(), version, walletId, reason);
    }

    public WalletId getWalletId() { return walletId; }
    public String getReason() { return reason; }
}
