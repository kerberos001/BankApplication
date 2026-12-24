package com.devsu.hackerearth.backend.account.model.dto;

import java.util.Date;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDto {

	private Long id;
	@Temporal(TemporalType.TIMESTAMP)
  private Date date;
	private String type;
	private double amount;
	private double balance;
	private Long accountId;
}
