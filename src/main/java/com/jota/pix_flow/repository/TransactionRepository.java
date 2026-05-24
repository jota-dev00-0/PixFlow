package com.jota.pix_flow.repository;

import com.jota.pix_flow.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Transaction findByTransactionId(UUID transactionId);

    @Override
    Optional<Transaction> findById(Long aLong);

}
