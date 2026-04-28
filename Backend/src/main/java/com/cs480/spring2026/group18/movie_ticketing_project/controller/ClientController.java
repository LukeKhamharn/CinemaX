package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RewardStatusDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client")
public class ClientController {
    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/me")
    public ResponseEntity<ClientDto> getClient(Authentication authentication) {
        return ResponseEntity.ok(clientService.getClient(authentication.getName()));
    }

    @PutMapping("/update-description")
    public ResponseEntity<String> updateDescription(@RequestParam String description, Authentication authentication) {
        try {
            clientService.updateDescription(authentication.getName(), description);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/reward-status")
    public RewardStatusDto rewardStatus(Authentication authentication) {
        return clientService.getRewardStatus(authentication.getName());
    }
}
