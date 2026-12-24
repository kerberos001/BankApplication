package com.devsu.hackerearth.backend.account.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.account.mapper.AccountMapper;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

	private final AccountRepository accountRepository;

	public AccountServiceImpl(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

    @Override
    public List<AccountDto> getAll() {
        // Get all accounts
		return accountRepository.findAll()
        .stream()
        .map(AccountMapper::toDto)
        .collect(Collectors.toList());
    }

    @Override
    public AccountDto getById(Long id) {
        // Get accounts by id
        Account account = accountRepository.findById(id)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

		return AccountMapper.toDto(account);
    }

    @Override
    public AccountDto create(AccountDto accountDto) {
        // Create account
        Account account = AccountMapper.toEntity(accountDto);
        account.setId(null);
        Account savedAccount = accountRepository.save(account);
		return AccountMapper.toDto(savedAccount);
    }

    @Override
    public AccountDto update(AccountDto accountDto) {
        // Update account

        Account account = accountRepository.findById(accountDto.getId())
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        account.setNumber(accountDto.getNumber());
        account.setType(accountDto.getType());
        account.setInitialAmount(accountDto.getInitialAmount());
        account.setActive(accountDto.isActive());
        account.setClientId(accountDto.getClientId());

        Account savedAccount = accountRepository.save(account);

		return AccountMapper.toDto(savedAccount);
    }

    @Override
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        // Partial update account
        Account account = accountRepository.findById(id)
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        account.setActive(partialAccountDto.isActive());
        Account savedAccount = accountRepository.save(account);

		return AccountMapper.toDto(savedAccount);
    }

    @Override
    public void deleteById(Long id) {
        // Delete account
        if(!accountRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
        }
        accountRepository.deleteById(id);
    }

}
