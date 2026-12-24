package com.devsu.hackerearth.backend.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.client.controller.ClientController;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.Person;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;
import com.devsu.hackerearth.backend.client.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class sampleTest {

	private ClientService clientService = mock(ClientService.class);
	private ClientController clientController = new ClientController(clientService);

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ClientRepository clientRepository;

    @Test
    void createClientTest() {
        // Arrange
        ClientDto newClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        ClientDto createdClient = new ClientDto(1L, "Dni", "Name", "Password", "Gender", 1, "Address", "9999999999", true);
        when(clientService.create(newClient)).thenReturn(createdClient);

        // Act
        ResponseEntity<ClientDto> response = clientController.create(newClient);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdClient, response.getBody());
    }


	@Test
	void clientDomainTest() {

		Client client = new Client();

		client.setId(1L);
        client.setName("Jose Lema");
        client.setDni("1712345678");
        client.setGender("Male");
        client.setAge(35);
        client.setAddress("Quito");
        client.setPhone("0991234567");
        client.setPassword("1234");
        client.setActive(true);

        assertNotNull(client);
        assertTrue(client instanceof Person);
        assertEquals(Long.valueOf(1L), client.getId());
        assertEquals("Jose Lema", client.getName());
        assertEquals("1712345678", client.getDni());
        assertEquals("Male", client.getGender());
        assertEquals(35, client.getAge());
        assertEquals("Quito", client.getAddress());
        assertEquals("0991234567", client.getPhone());
        assertEquals("1234", client.getPassword());
        assertTrue(client.isActive());

        client.setActive(false);

        assertFalse(client.isActive());
	}

    @Test
    void clientIntegrationTest() throws Exception {

        ClientDto clientDto = new ClientDto();
        clientDto.setId(null);
        clientDto.setName("Jose Lema");
        clientDto.setDni("1712345678");
        clientDto.setGender("Male");
        clientDto.setAge(35);
        clientDto.setAddress("Quito");
        clientDto.setPhone("0991234567");
        clientDto.setPassword("1234");
        clientDto.setActive(true);

        String response = mockMvc.perform(post("/api/clients")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(clientDto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.name").value("Jose Lema"))
        .andExpect(jsonPath("$.dni").value("1712345678"))
        .andReturn()
        .getResponse()
        .getContentAsString();

        Long clientId = objectMapper.readTree(response)
        .get("id")
        .asLong();

        assertTrue(clientRepository.existsById(clientId));
        mockMvc.perform(get("/api/clients/{id}", clientId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(clientId.intValue()))
        .andExpect(jsonPath("$.name").value("Jose Lema"));


    }

}
