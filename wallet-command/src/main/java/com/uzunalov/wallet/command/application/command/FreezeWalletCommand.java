package com.uzunalov.wallet.command.application.command;

import com.uzunalov.wallet.common.command.BaseCommand;
import com.uzunalov.wallet.common.domain.WalletId;

import java.util.UUID;

public class FreezeWalletCommand extends BaseCommand {
    private final WalletId walletId;
    private final String reason;

    public FreezeWalletCommand(UUID id, WalletId walletId, String reason) {
        super(id);
        this.walletId = walletId;
        this.reason = reason;
    }

    public WalletId getWalletId() { return walletId; }
    public String getReason() { return reason; }
}
