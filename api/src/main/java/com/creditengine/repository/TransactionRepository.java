package com.creditengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {
    List<TransactionEntity> findByWalletIdOrderByPostedAtDesc(UUID walletId);

    @Query("SELECT t FROM TransactionEntity t WHERE t.tenantId = :tenantId ORDER BY t.postedAt DESC")
    List<TransactionEntity> findRecentByTenant(UUID tenantId,
        org.springframework.data.domain.Pageable pageable);
}
