package com.uzunalov.wallet.common.command;

import java.util.UUID;

public abstract class BaseCommand {
    private final UUID id;
    private String correlationId;

    protected BaseCommand(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
}
