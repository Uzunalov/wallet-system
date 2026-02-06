package com.uzunalov.wallet.command.infrastructure.repository;

import com.uzunalov.wallet.command.infrastructure.entity.SnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaSnapshotRepository extends JpaRepository<SnapshotEntity, UUID> {
}
