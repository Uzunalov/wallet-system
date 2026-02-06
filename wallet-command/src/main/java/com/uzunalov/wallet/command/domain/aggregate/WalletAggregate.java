package com.uzunalov.wallet.command.domain.aggregate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.uzunalov.wallet.command.domain.event.*;
import com.uzunalov.wallet.common.domain.DomainException;
import com.uzunalov.wallet.common.domain.Money;
import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WalletAggregate {
    private WalletId id;
    private Money balance;
    private boolean frozen;
    private int version = 0;
    @JsonIgnore
    private final List<BaseEvent> uncommittedChanges = new ArrayList<>();

    public WalletAggregate() {
    }

    // Command methods
    public static WalletAggregate open(WalletId id, String owner, Money initialBalance) {
        if (initialBalance.isNegative()) {
            throw new DomainException("Initial balance cannot be negative");
        }
        WalletAggregate aggregate = new WalletAggregate();
        aggregate.applyChange(new WalletOpenedEvent(UUID.randomUUID(), 1, id, owner, initialBalance));
        return aggregate;
    }

    public void deposit(Money amount) {
        if (frozen) throw new DomainException("Wallet is frozen");
        if (amount.isNegative()) throw new DomainException("Deposit amount must be positive");
        applyChange(new MoneyDepositedEvent(UUID.randomUUID(), version + 1, id, amount));
    }

    public void withdraw(Money amount) {
        if (frozen) throw new DomainException("Wallet is frozen");
        if (amount.isNegative()) throw new DomainException("Withdrawal amount must be positive");
        if (!balance.isGreaterThanOrEqual(amount)) {
            throw new DomainException("Insufficient funds");
        }
        applyChange(new MoneyWithdrawnEvent(UUID.randomUUID(), version + 1, id, amount));
    }

    public void freeze(String reason) {
        if (frozen) return;
        applyChange(new WalletFrozenEvent(UUID.randomUUID(), version + 1, id, reason));
    }

    // Event application
    private void applyChange(BaseEvent event) {
        apply(event);
        uncommittedChanges.add(event);
    }

    public void loadFromHistory(List<BaseEvent> history) {
        history.forEach(this::apply);
    }

    private void apply(BaseEvent event) {
        if (event instanceof WalletOpenedEvent e) {
            this.id = e.getWalletId();
            this.balance = e.getInitialBalance();
            this.frozen = false;
        } else if (event instanceof MoneyDepositedEvent e) {
            this.balance = this.balance.add(e.getAmount());
        } else if (event instanceof MoneyWithdrawnEvent e) {
            this.balance = this.balance.subtract(e.getAmount());
        } else if (event instanceof WalletFrozenEvent e) {
            this.frozen = true;
        }
        this.version = event.getVersion();
    }

    public List<BaseEvent> getUncommittedChanges() {
        return uncommittedChanges;
    }

    public void markChangesAsCommitted() {
        uncommittedChanges.clear();
    }

    public WalletId getId() {
        return id;
    }

    public int getVersion() {
        return version;
    }
}
