package com.uzunalov.wallet.command.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uzunalov.wallet.command.domain.aggregate.WalletAggregate;
import com.uzunalov.wallet.command.infrastructure.entity.EventEntity;
import com.uzunalov.wallet.command.infrastructure.entity.SnapshotEntity;
import com.uzunalov.wallet.command.infrastructure.repository.JpaEventRepository;
import com.uzunalov.wallet.command.infrastructure.repository.JpaSnapshotRepository;
import com.uzunalov.wallet.command.ports.EventPublisher;
import com.uzunalov.wallet.command.ports.EventStore;
import com.uzunalov.wallet.common.domain.DomainException;
import com.uzunalov.wallet.common.domain.WalletId;
import com.uzunalov.wallet.common.event.BaseEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JpaEventStore implements EventStore {
    private static final Logger log = LoggerFactory.getLogger(JpaEventStore.class);
    private final JpaEventRepository eventRepository;
    private final JpaSnapshotRepository snapshotRepository;
    private final EventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void saveEvents(WalletId aggregateId, List<BaseEvent> events, int expectedVersion) {
        log.info("Saving {} events for aggregate {}", events.size(), aggregateId.value());
        for (BaseEvent event : events) {
            event.setCorrelationId(MDC.get("correlationId"));
            EventEntity entity = new EventEntity();
            entity.setAggregateId(aggregateId.value());
            entity.setAggregateType(WalletAggregate.class.getSimpleName());
            entity.setVersion(event.getVersion());
            entity.setEventType(event.getClass().getName());
            entity.setEventData(serialize(event));
            entity.setTimestamp(event.getTimestamp());
            entity.setCorrelationId(event.getCorrelationId());
            eventRepository.save(entity);
            log.debug("Event persisted: {} (version {})", event.getClass().getSimpleName(), event.getVersion());
            eventPublisher.publish(event);
        }
        
        // Optional: Snapshot every 5 events
        if (!events.isEmpty()) {
            int lastVersion = events.get(events.size() - 1).getVersion();
            if (lastVersion % 5 == 0) {
                // This is a simplified snapshot trigger. In a real system, we'd reconstruct the aggregate and save it.
            }
        }
    }

    @Override
    public List<BaseEvent> getEvents(WalletId aggregateId) {
        return eventRepository.findByAggregateIdAndVersionGreaterThanOrderByVersionAsc(aggregateId.value(), 0)
                .stream()
                .map(this::deserialize)
                .collect(Collectors.toList());
    }

    public Optional<WalletAggregate> getAggregateWithSnapshot(WalletId aggregateId) {
        Optional<SnapshotEntity> snapshotOpt = snapshotRepository.findById(aggregateId.value());
        if (snapshotOpt.isPresent()) {
            log.info("Snapshot found for aggregate {} at version {}", aggregateId.value(), snapshotOpt.get().getVersion());
            SnapshotEntity snapshot = snapshotOpt.get();
            WalletAggregate aggregate = deserializeAggregate(snapshot.getAggregateData());
            List<BaseEvent> events = eventRepository.findByAggregateIdAndVersionGreaterThanOrderByVersionAsc(
                    aggregateId.value(), snapshot.getVersion())
                    .stream()
                    .map(this::deserialize)
                    .collect(Collectors.toList());
            aggregate.loadFromHistory(events);
            return Optional.of(aggregate);
        }
        return Optional.empty();
    }

    @Transactional
    public void saveSnapshot(WalletAggregate aggregate) {
        log.info("Saving snapshot for aggregate {} at version {}", aggregate.getId().value(), aggregate.getVersion());
        SnapshotEntity entity = new SnapshotEntity();
        entity.setAggregateId(aggregate.getId().value());
        entity.setAggregateType(aggregate.getClass().getSimpleName());
        entity.setVersion(aggregate.getVersion());
        entity.setAggregateData(serialize(aggregate));
        entity.setTimestamp(Instant.now());
        snapshotRepository.save(entity);
    }

    private String serialize(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new DomainException("Failed to serialize object", e);
        }
    }

    private BaseEvent deserialize(EventEntity entity) {
        try {
            Class<?> clazz = Class.forName(entity.getEventType());
            BaseEvent event = (BaseEvent) objectMapper.readValue(entity.getEventData(), clazz);
            event.setCorrelationId(entity.getCorrelationId());
            return event;
        } catch (Exception e) {
            throw new DomainException("Failed to deserialize event", e);
        }
    }

    private WalletAggregate deserializeAggregate(String data) {
        try {
            return objectMapper.readValue(data, WalletAggregate.class);
        } catch (JsonProcessingException e) {
            throw new DomainException("Failed to deserialize aggregate", e);
        }
    }
}
