package com.devsu.hackerearth.backend.account;

import javax.transaction.Transactional;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;


import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AccountIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private AccountRepository accountRepository;

  @Test
  void accountCrudIntegrationTest() throws Exception {

    AccountDto dto = new AccountDto(
        null,
        "123456",
        "savings",
        1500.0,
        true,
        1L
        );

        String response = mockMvc.perform(post("/api/accounts")
      .contentType(MediaType.APPLICATION_JSON)
      .content(objectMapper.writeValueAsString(dto)))
      .andExpect(status().isCreated())
      .andExpect(jsonPath("$.id").isNumber())
      .andExpect(jsonPath("$.number").value("123456"))
      .andReturn()
      .getResponse()
      .getContentAsString();

      Long id = objectMapper.readTree(response).get("id").asLong();

      mockMvc.perform(get("/api/accounts/{id}", id))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(id))
      .andExpect(jsonPath("$.number").value("123456"));

      mockMvc.perform(get("/api/accounts"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$").isArray());

      dto.setId(id);
      dto.setNumber("654321");
      dto.setInitialAmount(2000.0);

      mockMvc.perform(put("/api/accounts/{id}",id)
      .contentType(MediaType.APPLICATION_JSON)
      .content(objectMapper.writeValueAsString(dto)))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.number").value("654321"))
      .andExpect(jsonPath("$.initialAmount").value(2000.0));


      mockMvc.perform(patch("/api/accounts/{id}", id)
      .contentType(MediaType.APPLICATION_JSON)
      .content("{\"active\":false}"))
      .andDo(print())
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.active").value(false));

      mockMvc.perform(delete("/api/accounts/{id}", id))
      .andExpect(status().isNoContent());

      assertFalse(accountRepository.existsById(id));

      mockMvc.perform(get("/api/accounts/{id}", id))
      .andExpect(status().isNotFound());

  }





}
