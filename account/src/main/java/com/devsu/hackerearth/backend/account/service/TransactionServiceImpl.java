package com.devsu.hackerearth.backend.account.service;


import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;


import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.account.mapper.TransactionMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientResponseDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialTransactionDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

	private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ClientIntegrationService clientIntegrationService;

	public TransactionServiceImpl(
        TransactionRepository transactionRepository,
        AccountRepository accountRepository,
        ClientIntegrationService clientIntegrationService
    ) {
		this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.clientIntegrationService = clientIntegrationService;
	}

    @Override
    public List<TransactionDto> getAll() {
        // Get all transactions
		return transactionRepository.findAll()
        .stream()
        .map(TransactionMapper::toDto)
        .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getById(Long id) {
        // Get transactions by id
        Transaction transaction = transactionRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Transaction not found"));
		return TransactionMapper.toDto(transaction);
    }

    @Override
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction
        Long accountId = transactionDto.getAccountId();
        Account account = accountRepository.findById(accountId)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        double currentBalance = transactionRepository.findFirstByAccountIdOrderByIdDesc(accountId)
        .map(Transaction::getBalance)
        .orElse(account.getInitialAmount());

        BigDecimal newBalance = BigDecimal.valueOf(currentBalance)
        .add(BigDecimal.valueOf(transactionDto.getAmount()));

        if (newBalance.signum() < 0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Saldo no disponible");
        }

        Transaction transaction = TransactionMapper.toEntity(transactionDto);
        transaction.setId(null);
        transaction.setBalance(newBalance.doubleValue());

        if ( transaction.getDate() == null) {
            transaction.setDate(new Date());
        }
        Transaction savedTransaction = transactionRepository.save(transaction);

		return TransactionMapper.toDto(savedTransaction);
    }

    @Override
    @Transactional(readOnly= true)
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        if ( dateTransactionStart == null ||
            dateTransactionEnd == null ||
        dateTransactionStart.after(dateTransactionEnd)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date range");
        }
        List<Account> accounts = accountRepository.findByClientId(clientId);
        if ( accounts.isEmpty() ) {
            return Collections.emptyList();
        }

        CompletableFuture<ClientResponseDto> clientFuture = clientIntegrationService.getClientById(clientId);

        Map<Long, Account> accountMap = accounts.stream()
        .collect(Collectors.toMap(Account::getId, Function.identity()));

        List<Long> accountIds = accounts.stream()
        .map(Account::getId)
        .collect(Collectors.toList());

        Date exclusiveEndDate = getExclusiveEndDate(dateTransactionEnd);

        List<Transaction> transactions = transactionRepository.findByAccountIdInAndDateGreaterThanEqualAndDateLessThanOrderByDateAscIdAsc(
            accountIds, dateTransactionStart, exclusiveEndDate);

            ClientResponseDto clientResponseDto = clientFuture.join();
            String clientName = clientResponseDto.getName();

		return transactions.stream()
        .map(transaction -> {
            Account account = accountMap.get(transaction.getAccountId());
            return new BankStatementDto(
                transaction.getDate(),
                clientName,
                account.getNumber(),
                account.getType(),
                account.getInitialAmount(),
                account.isActive(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalance()
            );
        }).collect(Collectors.toList());
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        // If you need it
		return transactionRepository.findFirstByAccountIdOrderByIdDesc(accountId)
        .map(TransactionMapper::toDto)
        .orElse(null) ;
    }

    @Override
    @Transactional
    public TransactionDto update(TransactionDto transactionDto) {

        Transaction transaction = transactionRepository.findById(transactionDto.getId())
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not foud"));

        transaction.setDate(transactionDto.getDate());
        transaction.setType(transactionDto.getType());
        transaction.setAmount(transactionDto.getAmount());
        transactionRepository.saveAndFlush(transaction);
        recalcularteBalances(transaction.getAccountId());

        return TransactionMapper.toDto(transaction);

    }

    @Override
    @Transactional
    public TransactionDto partialUpdate(Long id, PartialTransactionDto partialTransactionDto) {

        Transaction transaction = transactionRepository.findById(id)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        if (partialTransactionDto.getDate() != null) {
            transaction.setDate(partialTransactionDto.getDate());
        }

        if ( partialTransactionDto.getType() != null ) {
            transaction.setType(partialTransactionDto.getType());
        }

        if ( partialTransactionDto.getAmount() != null ) {
            transaction.setAmount(partialTransactionDto.getAmount());
        }

        transactionRepository.saveAndFlush(transaction);
        recalcularteBalances(transaction.getAccountId());

        return TransactionMapper.toDto(transaction);

    }


    @Override
    @Transactional
    public void deleteById(Long id) {

        Transaction transaction = transactionRepository.findById(id)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        Long accountId = transaction.getAccountId();
        transactionRepository.delete(transaction);
        transactionRepository.flush();
        recalcularteBalances(accountId);

    }





    private Date getExclusiveEndDate(Date endDate) {

        Calendar calendar= Calendar.getInstance();

        calendar.setTime(endDate);
        calendar.set(Calendar.HOUR_OF_DAY,  0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        calendar.add(Calendar.DAY_OF_MONTH, 1);

        return calendar.getTime();

    }

    private void recalcularteBalances(Long accountId) {

        Account account = accountRepository.findById(accountId)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByIdAsc(accountId);
        BigDecimal balance = BigDecimal.valueOf(account.getInitialAmount());

        for ( Transaction transaction: transactions ) {
            balance = balance.add(BigDecimal.valueOf(transaction.getAmount()));

            if ( balance.signum() < 0 ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saldo no disponible");
            }
            transaction.setBalance(balance.doubleValue());
        }

        transactionRepository.saveAll(transactions);

    }

}
