package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import com.devsu.hackerearth.backend.account.model.dto.ClientResponseDto;
import com.devsu.hackerearth.backend.account.service.ClientIntegrationService;

public class ClientIntegrationServiceTest {

  private final RestTemplate restTemplate = mock(RestTemplate.class);
  private final ClientIntegrationService clientIntegrationService = new ClientIntegrationService(restTemplate);

  @Test
  void getClientByIdTest() {

    Long clientId = 1L;

    ReflectionTestUtils.setField(clientIntegrationService, "clientServiceUrl", "http://localhost:8001");
    ClientResponseDto clientResponseDto = new ClientResponseDto();
    clientResponseDto.setId(clientId);
    clientResponseDto.setName("Jose Lema");

    when(restTemplate.getForObject("http://localhost:8001/api/clients/{id}", ClientResponseDto.class, clientId))
    .thenReturn(clientResponseDto);

    CompletableFuture<ClientResponseDto> future = clientIntegrationService.getClientById(clientId);

    ClientResponseDto ressult = future.join();

    assertNotNull(ressult);
    assertEquals(clientId, ressult.getId());
    assertEquals("Jose Lema", ressult.getName());

    verify(restTemplate,times(1)).getForObject(
      "http://localhost:8001/api/clients/{id}",
      ClientResponseDto.class,
      clientId
    );





  }








}
