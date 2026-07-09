package com.chamo.chamobilletera.repository;

import com.chamo.chamobilletera.entity.WalletEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<WalletEntity, Long> {
    Optional<WalletEntity> findByCustomer_Id(Long customerId);
}
