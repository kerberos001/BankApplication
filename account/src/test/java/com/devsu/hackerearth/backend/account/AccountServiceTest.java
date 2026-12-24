package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.service.AccountServiceImpl;

public class AccountServiceTest {


  private final AccountRepository accountRepository = mock(AccountRepository.class);

  private final AccountServiceImpl accountServiceImpl = new AccountServiceImpl(accountRepository);

  @Test
  void createAccountTest() {

    AccountDto accountDto = new AccountDto(
        null,
        "123456",
        "savings",
        1500.0,
        true,
        1L
        );

        when(accountRepository.save(any(Account.class)))
        .thenAnswer(invocation -> {
          Account account = invocation.getArgument(0);
           assertNull(account.getId());
           account.setId(1L);
           return account;
        });

        AccountDto result = accountServiceImpl.create(accountDto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("123456", result.getNumber());
        assertEquals("savings", result.getType());
        assertEquals(1500.0, result.getInitialAmount(), 0.001);
        assertEquals(1L, result.getClientId());
        assertTrue(result.isActive());

        verify(accountRepository, times(1)).save(any(Account.class));

  }

  @Test
  void getAllAccountsTest() {

    Account account = new Account();
    account.setId(1L);
    account.setNumber("123456");

    account.setType("savings");
    account.setInitialAmount(1500.0);
    account.setActive(true);
    account.setClientId(1L);

    when(accountRepository.findAll())
    .thenReturn(Arrays.asList(account));

    List<AccountDto> result = accountServiceImpl.getAll();

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(1L, result.get(0).getId());

    assertEquals("123456", result.get(0).getNumber());
    assertEquals("savings", result.get(0).getType());
    assertEquals(1500.0, result.get(0).getInitialAmount(), 0.001);
    assertEquals(1L, result.get(0).getClientId());
    assertTrue( result.get(0).isActive());

    verify(accountRepository, times(1)).findAll();

  }

  @Test
  void getAccountByIdTest() {

    Long id = 1L;

    Account account = new Account();
    account.setId(id);
    account.setNumber("123456");

    account.setType("savings");
    account.setInitialAmount(1500.0);
    account.setActive(true);
    account.setClientId(1L);


    when(accountRepository.findById(id))
    .thenReturn(Optional.of(account));

    AccountDto result = accountServiceImpl.getById(id);


    assertNotNull(result);
    assertEquals(id, result.getId());
    assertEquals("123456", result.getNumber());
    assertEquals("savings", result.getType());
    assertEquals(1500.0, result.getInitialAmount(), 0.001);
    assertEquals(1L, result.getClientId());
    assertTrue( result.isActive());

    verify(accountRepository, times(1)).findById(id);

  }

  @Test
  void updateAccountTest() {

    Long id = 1L;

    Account existingAccount = new Account();

    existingAccount.setId(id);
    existingAccount.setNumber("123456");

    existingAccount.setType("savings");
    existingAccount.setInitialAmount(1000.0);
    existingAccount.setActive(true);
    existingAccount.setClientId(1L);

    AccountDto dto = new AccountDto(
        id,
        "654321",
        "current",
        2000.0,
        false,
        2L
        );


    when(accountRepository.findById(id))
    .thenReturn(Optional.of(existingAccount));

    when(accountRepository.save(any(Account.class)))
    .thenAnswer(invocation -> invocation.getArgument(0));

    AccountDto result = accountServiceImpl.update(dto);


    assertNotNull(result);
    assertEquals(id, result.getId());
    assertEquals("654321", result.getNumber());
    assertEquals("current", result.getType());
    assertEquals(2000.0, result.getInitialAmount(), 0.001);
    assertEquals(2L, result.getClientId());
    assertFalse( result.isActive());


    verify(accountRepository, times(1)).findById(id);
    verify(accountRepository, times(1)).save(existingAccount);
  }

  @Test
  void partialUpdateAccountTest() {

    Long id = 1L;
    Account account = new Account();

    account.setId(id);
    account.setNumber("123456");

    account.setType("savings");
    account.setInitialAmount(1500.0);
    account.setActive(true);
    account.setClientId(1L);

    PartialAccountDto dto = new PartialAccountDto(false);

    when(accountRepository.findById(id))
    .thenReturn(Optional.of(account));

    when(accountRepository.save(any(Account.class)))
    .thenAnswer(invocation -> invocation.getArgument(0));

    AccountDto result = accountServiceImpl.partialUpdate(id, dto);

    assertNotNull(result);
    assertEquals(id, result.getId());
    assertEquals("123456", result.getNumber());
    assertEquals("savings", result.getType());
    assertEquals(1500.0, result.getInitialAmount(), 0.001);
    assertEquals(1L, result.getClientId());
    assertFalse( result.isActive());


    verify(accountRepository, times(1)).findById(id);
    verify(accountRepository, times(1)).save(account);

  }

  @Test
  void deleteAccountTest() {

    Long id = 1L;

    when(accountRepository.existsById(id))
    .thenReturn(true);

    accountServiceImpl.deleteById(id);

    verify(accountRepository, times(1)).existsById(id);
    verify(accountRepository, times(1)).deleteById(id);

  }





}
