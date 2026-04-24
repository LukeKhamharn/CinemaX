package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.RewardStatusDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.ClientRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client")
public class ClientController {
    private final ClientRepository clientRepository;

    public ClientController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<ClientDto> getClient(@RequestParam String email){
        return ResponseEntity.ok(clientService.getClient(email));
    }

    @PutMapping("/update-description")
    public ResponseEntity<Void> updateDescription(@RequestBody EmailDescriptionDto emailDescriptionDto) {
        try {
            clientService.updateDescription(emailDescriptionDto);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/reward-status")
    public RewardStatusDto rewardStatus(Authentication authentication) {
        return clientRepository.getRewardStatus(authentication.getName());
    }
}
