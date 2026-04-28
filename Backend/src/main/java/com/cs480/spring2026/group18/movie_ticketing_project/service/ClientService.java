package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RewardStatusDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.ClientRepository;
import org.springframework.stereotype.Service;

@Service
public class ClientService {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public ClientDto getClient(String email){
        if(!clientRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Email does not exist");
        }
        return clientRepository.getClient(email);
    }

    public void updateDescription(String email, String description) {
        if (description.isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }
        if(email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if(!clientRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email does not exist");
        }
        clientRepository.updateDescription(email, description);
    }

    public RewardStatusDto getRewardStatus(String name) {
        return clientRepository.getRewardStatus(name);
    }
}
