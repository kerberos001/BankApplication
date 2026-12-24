package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@DataJpaTest
public class ClientRepositoryTest {

  @Autowired
  private ClientRepository clientRepository;

  @Autowired
  private TestEntityManager entityManager;

  @Test
  void saveAndFindClientTest() {
    Client client = new Client();
    client.setAddress("Quito");
    client.setName("Jorge");
    client.setDni("1234567890");
    client.setPhone("099999999");
    client.setGender("Male");
    client.setAge(41);
    client.setPassword("password");
    client.setActive(true);

    Client saved = clientRepository.saveAndFlush(client);
    Long id = saved.getId();
    entityManager.clear();

    Client result = clientRepository.findById(id)
    .orElseThrow(AssertionError::new);

    assertNotNull(id);
    assertEquals(id, result.getId());
    assertTrue(result.isActive());
    assertEquals("Jorge", result.getName());
    assertEquals("1234567890", result.getDni());
    assertEquals(41, result.getAge());






  }



}
