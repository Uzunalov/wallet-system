package com.uzunalov.wallet.command.ports;

import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;

import java.util.List;

public interface EventStore {
    void saveEvents(WalletId aggregateId, List<BaseEvent> events, int expectedVersion);
    List<BaseEvent> getEvents(WalletId aggregateId);
}
