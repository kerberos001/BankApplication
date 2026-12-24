package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;
import com.devsu.hackerearth.backend.client.service.ClientServiceImpl;


public class ClientServiceTest {

  private final ClientRepository clientRepository = mock(ClientRepository.class);
  private final ClientServiceImpl clientService = new ClientServiceImpl(clientRepository);

  @Test
  void createClientTest() {

      ClientDto dto = new ClientDto(
        null,
        "1234567890",
        "Jorge",
        "Password",
        "Male",
        41,
        "Quito",
        "099999999",
        true);

        when(clientRepository.toEntity(any(ClientDto.class)))
        .thenCallRealMethod();

        when(clientRepository.toDto(any(Client.class)))
        .thenCallRealMethod();


        when(clientRepository.save(any(Client.class)))
        .thenAnswer(invocation -> {
          Client client = invocation.getArgument(0);
          client.setId(1L);
          return client;
        });

        ClientDto result = clientService.create(dto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(dto.getName(), result.getName());
        assertEquals(dto.getDni(), result.getDni());
        assertEquals(dto.getAge(), result.getAge());
        assertTrue(result.isActive());

        verify(clientRepository, times(1)).save(any(Client.class));

  }


  @Test
  void getAllClientTest() {

    Client client = new Client();
    client.setId(1L);
    client.setName("Carlos");

    Client client2 = new Client();
    client2.setId(2L);
    client2.setName("Jorge");

    when(clientRepository.findAll())
    .thenReturn(Arrays.asList(client, client2));

    when(clientRepository.toDto(any(Client.class)))
        .thenCallRealMethod();

    List<ClientDto> result = clientService.getAll();

    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("Carlos", result.get(0).getName());
    assertEquals("Jorge", result.get(1).getName());


        verify(clientRepository, times(1)).findAll();
        verify(clientRepository, times(2)).toDto(any(Client.class));

  }


  @Test
  void getByIdTest() {

      Long id = 1L;
      Client client = new Client();
      client.setId(id);
      client.setName("Jorge");

      when(clientRepository.findById(id)).thenReturn(Optional.of(client));
      when(clientRepository.toDto(any(Client.class))).thenCallRealMethod();

      ClientDto result = clientService.getById(id);

      assertNotNull(result);
      assertEquals(id, result.getId());
      assertEquals("Jorge", result.getName());

      verify(clientRepository, times(1)).findById(id);

  }

  @Test
  void getByIdNotFoundTest() {

    Long id = 99L;

    when(clientRepository.findById(id))
    .thenReturn(Optional.empty());

    ResponseStatusException exception = assertThrows(ResponseStatusException.class, ()-> clientService.getById(id));

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

    verify(clientRepository, times(1)).findById(id);

    verify(clientRepository, never()).toDto(any(Client.class));

  }

  @Test
  void updateClientTest() {

    Long id = 1L;

    Client existingClient = new Client();
    existingClient.setId(id);
    existingClient.setName("Jorge");

    ClientDto dto = new ClientDto(
      id,
      "1234567890",
      "Jorge",
      "Password",
      "Male",
      41,
      "Quito",
      "099999999",
      true
      );

      when(clientRepository.findById(id))
      .thenReturn(Optional.of(existingClient));

      when(clientRepository.save(any(Client.class)))
      .thenAnswer(invocation -> invocation.getArgument(0));

      when(clientRepository.toDto(any(Client.class)))
      .thenCallRealMethod();

      ClientDto result = clientService.update(dto);

      assertNotNull(result);
      assertEquals(id, result.getId());
      assertEquals(dto.getName(), result.getName());

      assertEquals(dto.getDni(), result.getDni());
      assertEquals(dto.getAddress(), result.getAddress());
      assertEquals(dto.getPhone(), result.getPhone());
      assertEquals(dto.getAge(), result.getAge());

      assertTrue(result.isActive());

      verify(clientRepository, times(1)).findById(id);
      verify(clientRepository, times(1)).save(existingClient);
  }

  @Test
  void updateClientNotFoundTest() {

    Long id = 99L;

    ClientDto dto = new ClientDto();
    dto.setId(id);
    dto.setName("Jorge");

    when(clientRepository.findById(id))
    .thenReturn(Optional.empty());

    ResponseStatusException exception =
    assertThrows(ResponseStatusException.class, () -> clientService.update(dto));

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

    verify(clientRepository, times(1)).findById(id);
    verify(clientRepository, never()).save(any(Client.class));
    verify(clientRepository, never()).toDto(any(Client.class));

  }

  @Test
  void partialUpdateClientTest(){

    Long id = 1L;

    Client existingClient = new Client();
    existingClient.setId(id);
    existingClient.setName("Jorge");
    existingClient.setDni("1234567890");
    existingClient.setAge(41);
    existingClient.setActive(true);

    PartialClientDto dto = new PartialClientDto(false);

    when(clientRepository.findById(id))
    .thenReturn(Optional.of(existingClient));

    when(clientRepository.save(any(Client.class)))
    .thenAnswer(invotion -> invotion.getArgument(0));

    when(clientRepository.toDto(any(Client.class)))
    .thenCallRealMethod();

    ClientDto result = clientService.partialUpdate(id, dto);

    assertNotNull(result);
    assertEquals(id, result.getId());
    assertFalse(result.isActive());
    assertEquals("Jorge", result.getName());
    assertEquals("1234567890", result.getDni());
    assertEquals(41, result.getAge());

    verify(clientRepository, times(1)).findById(id);
    verify(clientRepository, times(1)).save(existingClient);

  }

  @Test
  void partialUpdateClientNotFoundTest() {

    Long id = 99L;

    PartialClientDto dto = new PartialClientDto(false);

    when(clientRepository.findById(id))
    .thenReturn(Optional.empty());

    ResponseStatusException exception =
    assertThrows(ResponseStatusException.class, ()-> clientService.partialUpdate(id, dto));
    assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

    verify(clientRepository, never()).save(any(Client.class));
    verify(clientRepository, never()).toDto(any(Client.class));


  }

  @Test
  void deleteClientTest() {

    Long id = 1L;

    when(clientRepository.existsById(id))
    .thenReturn(true);

    doNothing()
    .when(clientRepository).deleteById(id);

    assertDoesNotThrow(()-> clientService.deleteById(id));

    verify(clientRepository, times(1)).existsById(id);
    verify(clientRepository, times(1)).deleteById(id);

  }


  @Test
  void deleteClientNotFoundTest() {

    Long id = 99L;

    when(clientRepository.existsById(id))
    .thenReturn(false);

    ResponseStatusException exception =
    assertThrows(ResponseStatusException.class, () -> clientService.deleteById(id));

    assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());

    verify(clientRepository, times(1)).existsById(id);
    verify(clientRepository, never()).deleteById(anyLong());

  }

}
