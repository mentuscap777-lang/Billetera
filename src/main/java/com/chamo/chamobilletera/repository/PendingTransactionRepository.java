package com.chamo.chamobilletera.repository;

import com.chamo.chamobilletera.entity.PendingTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PendingTransactionRepository extends JpaRepository<PendingTransactionEntity, Long> {
    Optional<PendingTransactionEntity> findBySessionId(String sessionId);
}
