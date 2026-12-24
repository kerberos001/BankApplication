package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.service.ClientService;

public class ClientControllerTest {

  private final ClientService clientService = mock(ClientService.class);
  private final ClientController clientController = new ClientController(clientService);

  @Test
  void getAllTest() {
    List<ClientDto> clients = List.of();
    when(clientService.getAll()).thenReturn(clients);

    ResponseEntity<List<ClientDto>> response = clientController.getAll();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(clients, response.getBody());

    verify(clientService, times(1)).getAll();
  }

  @Test
  void getByIdTest() {

    Long id = 1L;
    ClientDto clientDto = mock(ClientDto.class);

    when(clientService.getById(id)).thenReturn(clientDto);

    ResponseEntity<ClientDto> response = clientController.get(id);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(clientDto, response.getBody());

    verify(clientService, times(1)).getById(id);

  }

  @Test
  void updateClientTest() {

    Long id = 1L;
    ClientDto clientDto = new ClientDto(id, null, null, null, null, 0, null, null, false);
    ClientDto updatClientDto = new ClientDto(id, null, null, null, null, 0, null, null, false);
    updatClientDto.setId(id);

    when(clientService.update(clientDto))
    .thenReturn(updatClientDto);

    ResponseEntity<ClientDto> response = clientController.update(id, clientDto);

    assertEquals(HttpStatus.OK, response.getStatusCode());

    assertEquals(updatClientDto, response.getBody());
    assertEquals(id, clientDto.getId());

    verify(clientService).update(clientDto);

  }

    @Test
  void partialUpdateClientTest() {

    Long id = 1L;
    PartialClientDto partialClientDto = new PartialClientDto(false);
    ClientDto updateClientDto = new ClientDto(id, null, null, null, null, 0, null, null, false);
    updateClientDto.setId(id);

    when(clientService.partialUpdate(id, partialClientDto))
    .thenReturn(updateClientDto);

    ResponseEntity<ClientDto> response = clientController.partialUpdate(id, partialClientDto);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(updateClientDto, response.getBody());

    verify(clientService).partialUpdate(id, partialClientDto);

  }


    @Test
  void deleteClientTest() {

    Long id = 1L;
    ResponseEntity<Void> response = clientController.delete(id);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    assertNull(response.getBody());

    verify(clientService).deleteById(id);

  }




}
