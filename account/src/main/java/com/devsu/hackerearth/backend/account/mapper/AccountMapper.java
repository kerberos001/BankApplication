package com.devsu.hackerearth.backend.account.mapper;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;

public class AccountMapper {

  private AccountMapper() {}

  public static Account toEntity(AccountDto dto ) {
    Account account = new Account();
    account.setId(dto.getId());
    account.setNumber(dto.getNumber());
    account.setType(dto.getType());
    account.setInitialAmount(dto.getInitialAmount());
    account.setActive(dto.isActive());
    account.setClientId(dto.getClientId());

    return account;
  }

  public static AccountDto toDto(Account account) {

    return new AccountDto(
        account.getId(),
        account.getNumber(),
        account.getType(),
        account.getInitialAmount(),
        account.isActive(),
        account.getClientId()
        );

  }


}
