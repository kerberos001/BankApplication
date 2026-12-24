package com.devsu.hackerearth.backend.account.mapper;

import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

public class TransactionMapper {

  private TransactionMapper(){}

  public static Transaction toEntity(TransactionDto dto) {

    Transaction transaction = new Transaction();
    transaction.setId(dto.getId());
    transaction.setDate(dto.getDate());
    transaction.setType(dto.getType());
    transaction.setAmount(dto.getAmount());
    transaction.setBalance(dto.getBalance());
    transaction.setAccountId(dto.getAccountId());

    return transaction;

  }

  public static TransactionDto toDto(Transaction transaction) {

    return new TransactionDto(
      transaction.getId(),
      transaction.getDate(),
      transaction.getType(),
      transaction.getAmount(),
      transaction.getBalance(),
      transaction.getAccountId()
    );

  }




}
