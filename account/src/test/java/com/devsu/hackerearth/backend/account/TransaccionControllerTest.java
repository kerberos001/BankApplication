package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.account.controller.TransactionController;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialTransactionDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.TransactionService;

public class TransaccionControllerTest {

  private final TransactionService transactionService = mock(TransactionService.class);

  private final TransactionController transactionController = new TransactionController(transactionService);

  @Test
  void createTransactionTest() {

    Date date = new Date();

    TransactionDto dto = new TransactionDto(
      null,
      date,
      "deposit",
      500.0,
      0.0,
      1L
    );

    TransactionDto createdTransactionDto = new TransactionDto(
        1L,
        date,
        "deposit",
        500.0,
        2000.0,
        1L
        );

        when(transactionService.create(dto))
        .thenReturn(createdTransactionDto);

        ResponseEntity<TransactionDto> respose = transactionController.create(dto);

        assertEquals(HttpStatus.CREATED, respose.getStatusCode());
        assertNotNull(respose.getBody());
        assertEquals(createdTransactionDto, respose.getBody());
        assertEquals(500.0, respose.getBody().getAmount(), 0.001);
        assertEquals(2000.0, respose.getBody().getBalance(),0.001);

        verify(transactionService, times(1)).create(dto);

  }


  @Test
  void getAllTransactionsTest() {

    Date date = new Date();


    TransactionDto deposit = new TransactionDto(
      1L,
      date,
      "deposit",
      500.0,
      2000.0,
      1L
    );

    TransactionDto withdrawal = new TransactionDto(
      2L,
      date,
      "withdrawal",
      -300.0,
      1700.0,
      1L
    );

    List<TransactionDto> transactions = java.util.Arrays.asList(deposit, withdrawal);

    when(transactionService.getAll())
    .thenReturn(transactions);

    ResponseEntity<List<TransactionDto>> respose = transactionController.getAll();

    assertEquals(HttpStatus.OK, respose.getStatusCode());
    assertNotNull(respose.getBody());
    assertEquals(2, respose.getBody().size());
    assertEquals(transactions, respose.getBody());
    assertEquals(500.0, respose.getBody().get(0).getAmount(), 0.001);
    assertEquals(-300.0, respose.getBody().get(1).getAmount(),0.001);
    assertEquals(1700.0, respose.getBody().get(1).getBalance(),0.001);

    verify(transactionService, times(1)).getAll();

  }

  @Test
  void getTransactionByIdTest() {

    Long id = 1L;

    Date date = new Date();

    TransactionDto transactionDto = new TransactionDto(
      id,
      date,
      "deposit",
      500.0,
      2000.0,
      1L
    );
    when(transactionService.getById(id))
    .thenReturn(transactionDto);

    ResponseEntity<TransactionDto> respose = transactionController.get(id);

    assertEquals(HttpStatus.OK, respose.getStatusCode());
    assertNotNull(respose.getBody());
    assertEquals(id, respose.getBody().getId());
    assertEquals(date, respose.getBody().getDate());
    assertEquals("deposit", respose.getBody().getType());
    assertEquals(500.0, respose.getBody().getAmount(), 0.001);
    assertEquals(2000.0, respose.getBody().getBalance(),0.001);
    assertEquals(1L, respose.getBody().getAccountId());

    verify(transactionService, times(1)).getById(id);

  }

  @Test
  void resportTransactionsTest() throws Exception {

    Long clientId = 1L;
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    Date startDate = formatter.parse("2026-12-01");
    Date endDate = formatter.parse("2026-12-31");

    BankStatementDto statement = mock(BankStatementDto.class);
    List<BankStatementDto> statements = Collections.singletonList(statement);

    when(transactionService.getAllByAccountClientIdAndDateBetween(clientId, startDate, endDate))
    .thenReturn(statements);

    ResponseEntity<List<BankStatementDto>> respose = transactionController.report(
      clientId,
      startDate,
      endDate
    );

    assertEquals(HttpStatus.OK, respose.getStatusCode());
    assertNotNull(respose.getBody());
    assertEquals(1, respose.getBody().size());
    assertEquals(statements, respose.getBody());

    verify(transactionService, times(1)).getAllByAccountClientIdAndDateBetween(clientId, startDate, endDate);

  }

  @Test
  void updateTransactionTest() {

    Long id = 1L;
    Date date = new Date();

    TransactionDto dto = new TransactionDto(
      id,
      date,
      "withdrawal",
      -300.0,
      1700.0,
      1L
    );

    when(transactionService.update(dto))
    .thenReturn(dto);

    ResponseEntity<TransactionDto> response = transactionController.update(id, dto);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dto, response.getBody());

    verify(transactionService, times(1)).update(dto);

  }

  @Test
  void partialUpdateTransactionTest() {

    Long id = 1L;

    PartialTransactionDto partialTransactionDto = new PartialTransactionDto(
      null,
      null,
      -200.0
    );

    TransactionDto updateDto = new TransactionDto(
      id,
      new Date(),
      "withdrawal",
      -200.0,
      1800.0,
      1L
    );


    when(transactionService.partialUpdate(id, partialTransactionDto))
    .thenReturn(updateDto);

    ResponseEntity<TransactionDto> response = transactionController.partialUpdate(id, partialTransactionDto);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(updateDto, response.getBody());

    verify(transactionService, times(1)).partialUpdate(id, partialTransactionDto);

  }

  @Test
  void deleteTransactionTest() {

    Long id = 1L;

    ResponseEntity<Void> response = transactionController.delete(id);
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    assertNull(response.getBody());

    verify(transactionService, times(1)).deleteById(id);
  }





}
