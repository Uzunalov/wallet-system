package com.uzunalov.wallet.command.infrastructure.repository;

import com.uzunalov.wallet.command.infrastructure.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaEventRepository extends JpaRepository<EventEntity, Long> {
    List<EventEntity> findByAggregateIdAndVersionGreaterThanOrderByVersionAsc(UUID aggregateId, int version);
}
