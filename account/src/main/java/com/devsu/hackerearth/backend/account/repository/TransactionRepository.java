package com.devsu.hackerearth.backend.account.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devsu.hackerearth.backend.account.model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

  Optional<Transaction> findFirstByAccountIdOrderByIdDesc(Long accountId);

  List<Transaction> findByAccountIdInAndDateBetween(List<Long> accountIds, Date dateTransactionStart, Date dateTransactionEnd);

  List<Transaction> findByAccountIdInAndDateGreaterThanEqualAndDateLessThanOrderByDateAscIdAsc(List<Long> accountIds, Date startDate, Date endDate);

  List<Transaction> findByAccountIdOrderByIdAsc(Long accountId);
}
