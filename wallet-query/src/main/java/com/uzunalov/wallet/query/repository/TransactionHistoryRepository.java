package com.uzunalov.wallet.query.repository;

import com.uzunalov.wallet.query.projection.TransactionHistoryView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistoryView, UUID> {
    List<TransactionHistoryView> findByWalletIdOrderByTimestampDesc(UUID walletId);
}
