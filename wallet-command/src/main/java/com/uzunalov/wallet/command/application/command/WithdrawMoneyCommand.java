package com.uzunalov.wallet.command.application.command;

import com.uzunalov.wallet.common.command.BaseCommand;
import com.uzunalov.wallet.common.domain.Money;
import com.uzunalov.wallet.common.domain.WalletId;

import java.util.UUID;

public class WithdrawMoneyCommand extends BaseCommand {
    private final WalletId walletId;
    private final Money amount;

    public WithdrawMoneyCommand(UUID id, WalletId walletId, Money amount) {
        super(id);
        this.walletId = walletId;
        this.amount = amount;
    }

    public WalletId getWalletId() { return walletId; }
    public Money getAmount() { return amount; }
}
