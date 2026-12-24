package com.devsu.hackerearth.backend.account.service;

import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.model.dto.ClientResponseDto;



@Service
public class ClientIntegrationService {

  private final RestTemplate restTemplate;

  @Value("${client.service.url}")
  private String clientServiceUrl;

  public ClientIntegrationService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  @Async
  public CompletableFuture<ClientResponseDto> getClientById(Long clientId) {

    ClientResponseDto clientResponseDto = restTemplate.getForObject(clientServiceUrl+"/api/clients/{id}", ClientResponseDto.class, clientId);
    return CompletableFuture.completedFuture(clientResponseDto);
  }



}
