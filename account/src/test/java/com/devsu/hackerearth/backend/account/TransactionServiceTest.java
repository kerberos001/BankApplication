package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientResponseDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialTransactionDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;
import com.devsu.hackerearth.backend.account.service.ClientIntegrationService;
import com.devsu.hackerearth.backend.account.service.TransactionServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TransactionServiceTest {

  private final TransactionRepository transactionRepository = mock(TransactionRepository.class);

  private final AccountRepository accountRepository = mock(AccountRepository.class);

  private final ClientIntegrationService clientIntegrationService = mock(ClientIntegrationService.class);

  private final TransactionServiceImpl transactionServiceImpl = new TransactionServiceImpl(
    transactionRepository, accountRepository, clientIntegrationService);

  @Test
  void getAllTransactionsTest() {

    Date date = new Date();

    Transaction deposit = new Transaction();
    deposit.setId(1L);
    deposit.setDate(date);
    deposit.setType("deposit");
    deposit.setAmount(500.0);
    deposit.setBalance(2000.0);
    deposit.setAccountId(1L);

    Transaction withdrawal = new Transaction();
    withdrawal.setId(2L);
    withdrawal.setDate(date);
    withdrawal.setType("withdrawal");
    withdrawal.setAmount(-300.0);
    withdrawal.setBalance(1700.0);
    withdrawal.setAccountId(1L);

    when(transactionRepository.findAll())
    .thenReturn(Arrays.asList(deposit, withdrawal));

    List<TransactionDto> result = transactionServiceImpl.getAll();

    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("deposit", result.get(0).getType());
    assertEquals(500.0, result.get(0).getAmount(), 0.001);
    assertEquals(2000.0, result.get(0).getBalance(),0.001);

    assertEquals(2L, result.get(1).getId());

    assertEquals("withdrawal", result.get(1).getType());
    assertEquals(-300.0, result.get(1).getAmount(), 0.001);
    assertEquals(1700.0, result.get(1).getBalance(),0.001);

    verify(transactionRepository, times(1)).findAll();

  }

  @Test
  void getTransactionByIdTest() {

    Long id = 1L;
    Date date = new Date();

    Transaction transaction= new Transaction();
    transaction.setId(id);
    transaction.setDate(date);
    transaction.setType("deposit");
    transaction.setAmount(500.0);
    transaction.setBalance(2000.0);
    transaction.setAccountId(1L);


    when(transactionRepository.findById(id))
    .thenReturn(Optional.of(transaction));

    TransactionDto result = transactionServiceImpl.getById(id);

    assertNotNull(result);
    assertEquals(id, result.getId());
    assertEquals(date, result.getDate());
    assertEquals("deposit", result.getType());
    assertEquals(500.0, result.getAmount(), 0.001);
    assertEquals(2000.0, result.getBalance(),0.001);
    assertEquals(1L, result.getAccountId());

    verify(transactionRepository, times(1)).findById(id);

  }

  @Test
  void getLastByAccountIdTest() {

    Long accountId= 1L;
    Date date= new Date();

    Transaction transaction = new Transaction();
    transaction.setId(3L);
    transaction.setDate(date);
    transaction.setType("withdrawal");
    transaction.setAmount(-300.0);
    transaction.setBalance(1700.0);
    transaction.setAccountId(accountId);


    when(transactionRepository.findFirstByAccountIdOrderByIdDesc(accountId))
    .thenReturn(Optional.of(transaction));

    TransactionDto result= transactionServiceImpl.getLastByAccountId(accountId);

    assertNotNull(result);
    assertEquals(3L, result.getId());
    assertEquals(-300.0, result.getAmount(), 0.001);
    assertEquals(1700.0, result.getBalance(),0.001);
    assertEquals(accountId, result.getAccountId());

    verify(transactionRepository, times(1)).findFirstByAccountIdOrderByIdDesc(accountId);
  }

  @Test
  void createDepositTransactionTest() {

    Long accountId = 1L;

    Account account = new Account();
    account.setId(accountId);
    account.setInitialAmount(1500.0);
    account.setActive(true);

    TransactionDto dto = new TransactionDto(
      null,
      new Date(),
      "deposit",
      500.0,
      0.0,
      accountId
    );


    when(accountRepository.findById(accountId))
    .thenReturn(Optional.of(account));

    when(transactionRepository.findFirstByAccountIdOrderByIdDesc(accountId))
    .thenReturn(Optional.empty());

    when(transactionRepository.save(any(Transaction.class)))
    .thenAnswer(invocation -> {
      Transaction transaction = invocation.getArgument(0);
      transaction.setId(1L);
      return transaction;
    });

    TransactionDto result = transactionServiceImpl.create(dto);


    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals(500.0, result.getAmount(), 0.001);
    assertEquals(2000.0, result.getBalance(),0.001);
    assertEquals(accountId, result.getAccountId());

    verify(accountRepository, times(1)).findById(accountId);
    verify(transactionRepository, times(1)).findFirstByAccountIdOrderByIdDesc(accountId);
    verify(transactionRepository, times(1)).save(any(Transaction.class));

  }

  @Test
  void getBankStatementTest() throws Exception {

    Long clientId = 1L;
    Long accountId = 10L;

    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
    Date startDate = format.parse("2026-12-01");
    Date endDate = format.parse("2026-12-31");
    Date exclusiveDate = format.parse("2027-01-01");
    Date transactionDate = format.parse("2026-12-15");

    Account account= new Account();
    account.setId(accountId);
    account.setClientId(clientId);
    account.setNumber("478758");
    account.setType("savings");
    account.setInitialAmount(2000.0);
    account.setActive(true);

    Transaction transaction= new Transaction();

    transaction.setId(1L);
    transaction.setAccountId(accountId);
    transaction.setDate(transactionDate);
    transaction.setType("withdrawal");
    transaction.setAmount(-575.0);
    transaction.setBalance(1425.0);

    ClientResponseDto clientResponseDto = new ClientResponseDto();
    clientResponseDto.setId(clientId);
    clientResponseDto.setName("Jose Lema");

    when(clientIntegrationService.getClientById(clientId))
    .thenReturn(CompletableFuture.completedFuture(clientResponseDto));


    when(accountRepository.findByClientId(clientId))
    .thenReturn(Arrays.asList(account));

    when(transactionRepository.findByAccountIdInAndDateGreaterThanEqualAndDateLessThanOrderByDateAscIdAsc(
      Arrays.asList(accountId), startDate, exclusiveDate

    ))
    .thenReturn(Arrays.asList(transaction));

    List<BankStatementDto> result = transactionServiceImpl.getAllByAccountClientIdAndDateBetween(clientId, startDate, endDate);

     ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writerWithDefaultPrettyPrinter()
    .writeValueAsString(result);

    System.out.println("\n==================REPORTE BANCARIO ===========");
    System.out.println(json);
    System.out.println("\n==============================================");

    assertNotNull(result);
    assertEquals(1, result.size());

    BankStatementDto statement = result.get(0);

    assertEquals("Jose Lema", statement.getClient());
    assertEquals(transactionDate, statement.getDate());
    assertEquals("478758", statement.getAccountNumber());
    assertEquals("savings", statement.getAccountType());
    assertEquals(2000.0, statement.getInitialAmount(), 0.001);
    assertEquals("withdrawal", statement.getTransactionType());
    assertEquals(-575.0, statement.getAmount(),0.001);
    assertEquals(1425.0, statement.getBalance(), 0.001);
    assertTrue( statement.isActive());

    verify(accountRepository, times(1)).findByClientId(clientId);
    verify(clientIntegrationService, times(1)).getClientById(clientId);

  }

  @Test
  void updateTransactionTest() {

    Long accountId = 1L;

    Account account = new Account();
    account.setId(accountId);
    account.setInitialAmount(2000.0);

    Transaction first = buildTransaction(1L, accountId, -575.0, 1425.0);
    Transaction second = buildTransaction(2L, accountId, 100.0, 1525.0);
    TransactionDto dto = new TransactionDto(
      1L,
      new Date(),
      "withdrawal",
      -300.0,
      0.0,
      accountId
    );


    when(transactionRepository.findById(1L))
    .thenReturn(Optional.of(first));

    when(accountRepository.findById(accountId))
    .thenReturn(Optional.of(account));

    when(transactionRepository.findByAccountIdOrderByIdAsc(accountId))
    .thenReturn(Arrays.asList(first, second));

    TransactionDto result = transactionServiceImpl.update(dto);

    assertNotNull(result);
    assertEquals(-300.0, result.getAmount(), 0.001);
    assertEquals(1700.0, result.getBalance(), 0.001);
    assertEquals(1800.0, second.getBalance(), 0.001);

    verify(transactionRepository).saveAndFlush(first);
    verify(transactionRepository).saveAll(Arrays.asList(first, second));

  }

  @Test
  void partialUpdateTransactionTest() {

    Long accountId = 1L;

    Account account = new Account();
    account.setId(accountId);
    account.setInitialAmount(2000.0);

    Transaction transaction = buildTransaction(1L, accountId, -575.0, 1425.0);

    Date originalDate = transaction.getDate();
    PartialTransactionDto dto = new PartialTransactionDto(
      null,
      null,
      -200.0
    );


    when(transactionRepository.findById(1L))
    .thenReturn(Optional.of(transaction));

    when(accountRepository.findById(accountId))
    .thenReturn(Optional.of(account));

    when(transactionRepository.findByAccountIdOrderByIdAsc(accountId))
    .thenReturn(Arrays.asList(transaction));

    TransactionDto result = transactionServiceImpl.partialUpdate(1L, dto);


    assertNotNull(result);
    assertEquals(-200.0, result.getAmount(), 0.001);
    assertEquals(1800.0, result.getBalance(), 0.001);
    assertEquals(originalDate, result.getDate());
    assertEquals("withdrawal", result.getType());

    verify(transactionRepository).saveAndFlush(transaction);
    verify(transactionRepository).saveAll(Arrays.asList(transaction));
  }

  @Test
  void deleteTransactionTest() {


    Long accountId = 1L;

    Account account = new Account();
    account.setId(accountId);
    account.setInitialAmount(2000.0);

    Transaction first = buildTransaction(1L, accountId, -575.0, 1425.0);
    Transaction second = buildTransaction(2L, accountId, 100.0, 1525.0);


    when(transactionRepository.findById(1L))
    .thenReturn(Optional.of(first));

    when(accountRepository.findById(accountId))
    .thenReturn(Optional.of(account));

    when(transactionRepository.findByAccountIdOrderByIdAsc(accountId))
    .thenReturn(Arrays.asList(second));

    transactionServiceImpl.deleteById(1L);

    assertEquals(2100.0, second.getBalance(), 0.001);

    verify(transactionRepository).flush();
    verify(transactionRepository).saveAll(Arrays.asList(second));

  }

  @Test
  void updateTransactionInsufficientBalanceTest() {


    Long accountId = 1L;

    Account account = new Account();
    account.setId(accountId);
    account.setInitialAmount(2000.0);

    Transaction transaction = buildTransaction(1L, accountId, -575.0, 1425.0);

    TransactionDto dto = new TransactionDto(
      1L,
      new Date(),
      "withdrawal",
      -3000.0,
      0.0,
      accountId
    );

   when(transactionRepository.findById(1L))
    .thenReturn(Optional.of(transaction));

    when(accountRepository.findById(accountId))
    .thenReturn(Optional.of(account));

    when(transactionRepository.findByAccountIdOrderByIdAsc(accountId))
    .thenReturn(Arrays.asList(transaction));

    ResponseStatusException exception =
    assertThrows(ResponseStatusException.class, () -> transactionServiceImpl.update(dto));

    assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    assertEquals("Saldo no disponible", exception.getReason());

    verify(transactionRepository, never()).saveAll(anyList());

  }



  private Transaction buildTransaction(
    Long id,
    Long accountId,
    double amount,
    double balance
  ) {

    Transaction transaction = new Transaction();
    transaction.setId(id);
    transaction.setAccountId(accountId);
    transaction.setDate(new Date());
    transaction.setType(amount < 0? "withdrawal":"deposit");
    transaction.setAmount(amount);
    transaction.setBalance(balance);

    return transaction;

  }







}
