package com.chamo.chamobilletera.repository;

import com.chamo.chamobilletera.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByDocumentAndPhone(String document, String phone);

    boolean existsByDocument(String document);
}
