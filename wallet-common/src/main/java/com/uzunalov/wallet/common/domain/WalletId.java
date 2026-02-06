package com.uzunalov.wallet.common.domain;

import java.util.UUID;

public record WalletId(UUID value) {
    public WalletId {
        if (value == null) throw new IllegalArgumentException("Wallet ID cannot be null");
    }

    public static WalletId generate() {
        return new WalletId(UUID.randomUUID());
    }

    public static WalletId fromString(String value) {
        return new WalletId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
