package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

@Service
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;

	public ClientServiceImpl(ClientRepository clientRepository) {
		this.clientRepository = clientRepository;
	}

	@Override
	public List<ClientDto> getAll() {
		// Get all clients

		return clientRepository.findAll().stream().map(clientRepository::toDto)
		.collect(Collectors.toList());
	}

	@Override
	public ClientDto getById(Long id) {
		// Get clients by id
		return clientRepository.findById(id)
		.map(clientRepository::toDto)
		.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));


	}

	@Override
	public ClientDto create(ClientDto clientDto) {
		// Create client
		Client client = this.clientRepository.toEntity(clientDto);
		client.setId(null);

		Client savedClient = this.clientRepository.save(client);

		return this.clientRepository.toDto(savedClient);
	}

	@Override
	public ClientDto update(ClientDto clientDto) {
		// Update client
		Client client = this.clientRepository.findById(clientDto.getId())
		.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));

    client.setDni(clientDto.getDni());
    client.setName(clientDto.getName());
    client.setPassword(clientDto.getPassword());
    client.setGender(clientDto.getGender());
    client.setAge(clientDto.getAge());
    client.setAddress(clientDto.getAddress());
    client.setPhone(clientDto.getPhone());
    client.setActive(clientDto.isActive());

		Client savedClient = clientRepository.save(client);

		return clientRepository.toDto(savedClient);
	}

	@Override
    public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
        // Partial update account
			Client client = clientRepository.findById(id)
			.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));

			client.setActive(partialClientDto.isActive());

		Client savedClient = clientRepository.save(client);

		return clientRepository.toDto(savedClient);

    }

	@Override
	public void deleteById(Long id) {
		// Delete client
		if(!clientRepository.existsById(id)){
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found");
		}
		clientRepository.deleteById(id);
	}
}
