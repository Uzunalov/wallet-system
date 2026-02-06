package com.uzunalov.wallet.query.listener;

import com.uzunalov.wallet.command.domain.event.MoneyDepositedEvent;
import com.uzunalov.wallet.command.domain.event.MoneyWithdrawnEvent;
import com.uzunalov.wallet.command.domain.event.WalletFrozenEvent;
import com.uzunalov.wallet.command.domain.event.WalletOpenedEvent;
import com.uzunalov.wallet.query.projection.TransactionHistoryView;
import com.uzunalov.wallet.query.projection.WalletBalanceView;
import com.uzunalov.wallet.query.repository.TransactionHistoryRepository;
import com.uzunalov.wallet.query.repository.WalletBalanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class WalletEventListener {
    private static final Logger log = LoggerFactory.getLogger(WalletEventListener.class);
    private final WalletBalanceRepository balanceRepository;
    private final TransactionHistoryRepository historyRepository;

    public WalletEventListener(WalletBalanceRepository balanceRepository, TransactionHistoryRepository historyRepository) {
        this.balanceRepository = balanceRepository;
        this.historyRepository = historyRepository;
    }

    @EventListener
    @Transactional
    public void on(WalletOpenedEvent event) {
        log.info("Projecting WalletOpenedEvent for wallet {}", event.getWalletId().value());
        balanceRepository.save(new WalletBalanceView(
                event.getWalletId().value(),
                event.getOwner(),
                event.getInitialBalance().amount(),
                event.getInitialBalance().currency().getCurrencyCode(),
                false
        ));
        historyRepository.save(new TransactionHistoryView(
                event.getId(),
                event.getWalletId().value(),
                "OPEN",
                event.getInitialBalance().amount(),
                event.getInitialBalance().currency().getCurrencyCode(),
                event.getTimestamp()
        ));
    }

    @EventListener
    @Transactional
    public void on(MoneyDepositedEvent event) {
        log.info("Projecting MoneyDepositedEvent for wallet {}", event.getWalletId().value());
        balanceRepository.findById(event.getWalletId().value()).ifPresent(view -> {
            view.setBalance(view.getBalance().add(event.getAmount().amount()));
            balanceRepository.save(view);
        });
        historyRepository.save(new TransactionHistoryView(
                event.getId(),
                event.getWalletId().value(),
                "DEPOSIT",
                event.getAmount().amount(),
                event.getAmount().currency().getCurrencyCode(),
                event.getTimestamp()
        ));
    }

    @EventListener
    @Transactional
    public void on(MoneyWithdrawnEvent event) {
        log.info("Projecting MoneyWithdrawnEvent for wallet {}", event.getWalletId().value());
        balanceRepository.findById(event.getWalletId().value()).ifPresent(view -> {
            view.setBalance(view.getBalance().subtract(event.getAmount().amount()));
            balanceRepository.save(view);
        });
        historyRepository.save(new TransactionHistoryView(
                event.getId(),
                event.getWalletId().value(),
                "WITHDRAWAL",
                event.getAmount().amount(),
                event.getAmount().currency().getCurrencyCode(),
                event.getTimestamp()
        ));
    }

    @EventListener
    @Transactional
    public void on(WalletFrozenEvent event) {
        log.info("Projecting WalletFrozenEvent for wallet {}", event.getWalletId().value());
        balanceRepository.findById(event.getWalletId().value()).ifPresent(view -> {
            view.setFrozen(true);
            balanceRepository.save(view);
        });
    }
}
