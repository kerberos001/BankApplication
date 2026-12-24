package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.account.controller.AccountController;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.service.AccountService;

public class AccountControllerTest {

  private final AccountService accountService = mock(AccountService.class);
  private final AccountController accountController = new AccountController(accountService);

  @Test
  void getAllAccountsTest() {

    AccountDto accountDto = new AccountDto(
      1L,
      "123456",
      "saving",
      1000.0,
      true,
      1L
      );

      List<AccountDto> accounts = Arrays.asList(accountDto);

      when(accountService.getAll()).thenReturn(accounts);

      ResponseEntity<List<AccountDto>> response = accountController.getAll();

      assertNotNull(response);
      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertEquals(accounts, response.getBody());
      verify(accountService, times(1)).getAll();

  }

  @Test
  void getAccountByIdTest() {

    Long id = 1L;

    AccountDto accountDto = new AccountDto(
      id,
      "123456",
      "savings",
      1000.0,
      true,
      1L
    );

    when(accountService.getById(id)).thenReturn(accountDto);

    ResponseEntity<AccountDto> response = accountController.get(id);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(accountDto, response.getBody());

    verify(accountService, times(1)).getById(id);

  }

  @Test
  void updateAccountTest() {

    Long id = 1L;

    AccountDto accountDto = new AccountDto(
      id,
      "123456",
      "savings",
      1500.0,
      true,
      1L
      );

      when(accountService.update(accountDto)).thenReturn(accountDto);

      ResponseEntity<AccountDto> response = accountController.update(id, accountDto);

      assertNotNull(response);
      assertEquals(HttpStatus.OK, response.getStatusCode());
      assertEquals(accountDto, response.getBody());

      verify(accountService, times(1)).update(accountDto);

  }

  @Test
  void partialUpdateAccountTest() {

    Long id = 1L;

    PartialAccountDto partialAccountDto = new PartialAccountDto(false);
    AccountDto updateAccountDto = new AccountDto(id, "123456", "saving", 1500.0, false, 1L);

    when(accountService.partialUpdate(id, partialAccountDto)).thenReturn(updateAccountDto);
    ResponseEntity<AccountDto> response = accountController.partialUpdate(id, partialAccountDto);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(updateAccountDto, response.getBody());
    assertFalse(response.getBody().isActive());

    verify(accountService, times(1)).partialUpdate(id, partialAccountDto);


  }


  @Test
  void deleteAccountTest() {

    Long id = 1L;

    AccountDto accountDto = new AccountDto(
      id,
      "123456",
      "savings",
      200.0,
      true,
      1L
      );


    when(accountService.getById(id)).thenReturn(accountDto);

    doNothing().when(accountService).deleteById(id);

    ResponseEntity<Void> response = accountController.delete(id);

    assertNotNull(response);
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    assertNull(response.getBody());

    verify(accountService, times(1)).deleteById(id);

  }



}
