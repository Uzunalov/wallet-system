package com.uzunalov.wallet.command.ports;

import com.uzunalov.wallet.common.event.BaseEvent;

public interface EventPublisher {
    void publish(BaseEvent event);
}
