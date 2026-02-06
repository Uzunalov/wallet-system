package com.uzunalov.wallet.common.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public abstract class BaseEvent {
    private final UUID id;
    private final Instant timestamp;
    private final int version;
    private String correlationId;

    @JsonCreator
    protected BaseEvent(
            @JsonProperty("id") UUID id,
            @JsonProperty("timestamp") Instant timestamp,
            @JsonProperty("version") int version) {
        this.id = id;
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.version = version;
    }

    protected BaseEvent(UUID id, int version) {
        this(id, Instant.now(), version);
    }

    public UUID getId() {
        return id;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getVersion() {
        return version;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
}
