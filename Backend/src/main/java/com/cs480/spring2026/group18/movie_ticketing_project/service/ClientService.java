package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.EmailDescriptionDto;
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
        return clientRepository.getClient(email);
    }

    public void updateDescription(EmailDescriptionDto emailDescriptionDto) {
        if (emailDescriptionDto.getDescription() == null || emailDescriptionDto.getDescription().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty");
        }
        if(emailDescriptionDto.getEmail() == null || emailDescriptionDto.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        if(!clientRepository.existsByEmail(emailDescriptionDto.getEmail())) {
            throw new IllegalArgumentException("Email does not exist");
        }
        clientRepository.updateDescription(emailDescriptionDto);
    }

    public RewardStatusDto getRewardStatus(String name) {
        return clientRepository.getRewardStatus(name);
    }
}
