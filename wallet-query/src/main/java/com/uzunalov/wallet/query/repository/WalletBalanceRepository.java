package com.uzunalov.wallet.query.repository;

import com.uzunalov.wallet.query.projection.WalletBalanceView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface WalletBalanceRepository extends JpaRepository<WalletBalanceView, UUID> {
}
