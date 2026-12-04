package com.example.banking.repository;

import com.example.banking.entity.LedgerEntry;
import com.example.banking.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    Page<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(Long accountId, Pageable pageable);

    List<LedgerEntry> findByAccountIdAndCreatedAtBetweenOrderByCreatedAtAsc(
        Long accountId, LocalDateTime from, LocalDateTime to);

    @Query("SELECT DISTINCT le.transaction FROM LedgerEntry le " +
           "WHERE le.account.id IN :accountIds ORDER BY le.transaction.createdAt DESC")
    List<Transaction> findRecentTransactions(@Param("accountIds") List<Long> accountIds, Pageable pageable);

    @Query("SELECT COUNT(DISTINCT le.transaction) FROM LedgerEntry le " +
           "WHERE le.account.id IN :accountIds")
    long countTransactionsForAccounts(@Param("accountIds") List<Long> accountIds);
}