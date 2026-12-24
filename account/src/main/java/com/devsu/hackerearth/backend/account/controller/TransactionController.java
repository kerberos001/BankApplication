package com.devsu.hackerearth.backend.account.controller;

import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialTransactionDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

	public TransactionController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}

    public ResponseEntity<List<TransactionDto>> getAll(){
		// api/transactions
		// Get all transactions
		List<TransactionDto> transactionDtos = transactionService.getAll();
		return ResponseEntity.ok(transactionDtos);
	}

	@GetMapping("/{id}")
    public ResponseEntity<TransactionDto> get(@PathVariable Long id){
		// api/transactions/{id}
		// Get transactions by id
		TransactionDto transactionDto = transactionService.getById(id);

		if (transactionDto == null) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(transactionDto);
	}

	@PostMapping
	public ResponseEntity<TransactionDto> create(@RequestBody TransactionDto transactionDto){
		// api/transactions
		// Create transactions
		TransactionDto result = transactionService.create(transactionDto);

		return ResponseEntity.status(HttpStatus.CREATED).body(result);
	}

	@GetMapping("/clients/{clientId}/report")
	public ResponseEntity<List<BankStatementDto>> report(@PathVariable Long clientId,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateTransactionStart,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateTransactionEnd) {
		// api/transactions/clients/{clientId}/report
        // Get report
				List<BankStatementDto> result = transactionService.getAllByAccountClientIdAndDateBetween(
					clientId, dateTransactionStart, dateTransactionEnd);

        return ResponseEntity.ok(result);
	}

	@PutMapping("/{id}")
	public ResponseEntity<TransactionDto> update(@PathVariable Long id, @RequestBody TransactionDto transactionDto) {

		transactionDto.setId(id);
		return ResponseEntity.ok(transactionService.update(transactionDto));
	}

	@PatchMapping("/{id}")
	public ResponseEntity<TransactionDto> partialUpdate(@PathVariable Long id, @RequestBody PartialTransactionDto partialTransactionDto) {

		return ResponseEntity.ok(transactionService.partialUpdate(id, partialTransactionDto));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {

		transactionService.deleteById(id);
		return ResponseEntity.noContent().build();

	}



}
