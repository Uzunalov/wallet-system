package com.uzunalov.wallet.command.application.command;

import com.uzunalov.wallet.common.command.BaseCommand;
import com.uzunalov.wallet.common.domain.Money;
import com.uzunalov.wallet.common.domain.WalletId;

import java.util.UUID;

public class OpenWalletCommand extends BaseCommand {
    private final WalletId walletId;
    private final String owner;
    private final Money initialBalance;

    public OpenWalletCommand(UUID id, WalletId walletId, String owner, Money initialBalance) {
        super(id);
        this.walletId = walletId;
        this.owner = owner;
        this.initialBalance = initialBalance;
    }

    public WalletId getWalletId() { return walletId; }
    public String getOwner() { return owner; }
    public Money getInitialBalance() { return initialBalance; }
}
