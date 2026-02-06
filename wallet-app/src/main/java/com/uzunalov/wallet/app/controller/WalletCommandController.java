package com.uzunalov.wallet.app.controller;

import com.uzunalov.wallet.app.dto.OpenWalletRequest;
import com.uzunalov.wallet.app.dto.TransactionRequest;
import com.uzunalov.wallet.command.application.command.DepositMoneyCommand;
import com.uzunalov.wallet.command.application.command.FreezeWalletCommand;
import com.uzunalov.wallet.command.application.command.OpenWalletCommand;
import com.uzunalov.wallet.command.application.command.WithdrawMoneyCommand;
import com.uzunalov.wallet.command.application.handler.WalletCommandHandler;
import com.uzunalov.wallet.common.domain.Money;
import com.uzunalov.wallet.common.domain.WalletId;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/commands/wallets")
public class WalletCommandController {
    private final WalletCommandHandler commandHandler;

    public WalletCommandController(WalletCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping
    public ResponseEntity<String> openWallet(@RequestBody OpenWalletRequest request) {
        WalletId walletId = WalletId.generate();
        OpenWalletCommand command = new OpenWalletCommand(
                UUID.randomUUID(),
                walletId,
                request.owner(),
                Money.of(request.initialBalance(), request.currency())
        );
        command.setCorrelationId(MDC.get("correlationId"));
        commandHandler.handle(command);
        return ResponseEntity.ok(walletId.toString());
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Void> deposit(@PathVariable String id, @RequestBody TransactionRequest request) {
        DepositMoneyCommand command = new DepositMoneyCommand(
                UUID.randomUUID(),
                WalletId.fromString(id),
                Money.of(request.amount(), request.currency())
        );
        command.setCorrelationId(MDC.get("correlationId"));
        commandHandler.handle(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Void> withdraw(@PathVariable String id, @RequestBody TransactionRequest request) {
        WithdrawMoneyCommand command = new WithdrawMoneyCommand(
                UUID.randomUUID(),
                WalletId.fromString(id),
                Money.of(request.amount(), request.currency())
        );
        command.setCorrelationId(MDC.get("correlationId"));
        commandHandler.handle(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/freeze")
    public ResponseEntity<Void> freeze(@PathVariable String id, @RequestParam String reason) {
        FreezeWalletCommand command = new FreezeWalletCommand(
                UUID.randomUUID(),
                WalletId.fromString(id),
                reason
        );
        command.setCorrelationId(MDC.get("correlationId"));
        commandHandler.handle(command);
        return ResponseEntity.ok().build();
    }
}
