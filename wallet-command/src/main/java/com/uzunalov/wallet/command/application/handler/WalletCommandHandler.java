package com.uzunalov.wallet.command.application.handler;

import com.uzunalov.wallet.command.application.command.DepositMoneyCommand;
import com.uzunalov.wallet.command.application.command.FreezeWalletCommand;
import com.uzunalov.wallet.command.application.command.OpenWalletCommand;
import com.uzunalov.wallet.command.application.command.WithdrawMoneyCommand;
import com.uzunalov.wallet.command.domain.aggregate.WalletAggregate;
import com.uzunalov.wallet.command.infrastructure.JpaEventStore;
import com.uzunalov.wallet.command.ports.EventStore;
import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WalletCommandHandler {
    private static final Logger log = LoggerFactory.getLogger(WalletCommandHandler.class);
    private final JpaEventStore eventStore;

    public WalletCommandHandler(JpaEventStore eventStore) {
        this.eventStore = eventStore;
    }

    @Transactional
    public void handle(OpenWalletCommand command) {
        log.info("Handling OpenWalletCommand for wallet {}", command.getWalletId().value());
        WalletAggregate aggregate = WalletAggregate.open(
                command.getWalletId(),
                command.getOwner(),
                command.getInitialBalance()
        );
        eventStore.saveEvents(aggregate.getId(), aggregate.getUncommittedChanges(), -1);
        aggregate.markChangesAsCommitted();
        log.info("Wallet {} opened successfully", aggregate.getId().value());
    }

    @Transactional
    public void handle(DepositMoneyCommand command) {
        log.info("Handling DepositMoneyCommand for wallet {}", command.getWalletId().value());
        WalletAggregate aggregate = loadAggregate(command.getWalletId());
        int expectedVersion = aggregate.getVersion();
        aggregate.deposit(command.getAmount());
        eventStore.saveEvents(aggregate.getId(), aggregate.getUncommittedChanges(), expectedVersion);
        aggregate.markChangesAsCommitted();
        log.info("Deposit to wallet {} successful", aggregate.getId().value());
    }

    @Transactional
    public void handle(WithdrawMoneyCommand command) {
        log.info("Handling WithdrawMoneyCommand for wallet {}", command.getWalletId().value());
        WalletAggregate aggregate = loadAggregate(command.getWalletId());
        int expectedVersion = aggregate.getVersion();
        aggregate.withdraw(command.getAmount());
        eventStore.saveEvents(aggregate.getId(), aggregate.getUncommittedChanges(), expectedVersion);
        aggregate.markChangesAsCommitted();
        log.info("Withdrawal from wallet {} successful", aggregate.getId().value());
    }

    @Transactional
    public void handle(FreezeWalletCommand command) {
        log.info("Handling FreezeWalletCommand for wallet {}", command.getWalletId().value());
        WalletAggregate aggregate = loadAggregate(command.getWalletId());
        int expectedVersion = aggregate.getVersion();
        aggregate.freeze(command.getReason());
        eventStore.saveEvents(aggregate.getId(), aggregate.getUncommittedChanges(), expectedVersion);
        aggregate.markChangesAsCommitted();
        log.info("Wallet {} frozen successfully", aggregate.getId().value());
    }

    private WalletAggregate loadAggregate(WalletId walletId) {
        return eventStore.getAggregateWithSnapshot(walletId)
                .orElseGet(() -> {
                    log.debug("Snapshot not found for wallet {}, loading from full history", walletId.value());
                    List<BaseEvent> events = eventStore.getEvents(walletId);
                    if (events.isEmpty()) {
                        throw new RuntimeException("Aggregate not found: " + walletId.value());
                    }
                    WalletAggregate aggregate = new WalletAggregate();
                    aggregate.loadFromHistory(events);
                    return aggregate;
                });
    }
}
