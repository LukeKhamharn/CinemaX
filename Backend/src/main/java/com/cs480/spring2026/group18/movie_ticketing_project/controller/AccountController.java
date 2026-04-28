package com.cs480.spring2026.group18.movie_ticketing_project.controller;

import com.cs480.spring2026.group18.movie_ticketing_project.config.GuestProperties;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.AccountDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RegistrationRequestDto;
import com.cs480.spring2026.group18.movie_ticketing_project.service.JwtService;
import com.cs480.spring2026.group18.movie_ticketing_project.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AccountController {
    private final RegistrationService registrationService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final GuestProperties guestProperties;

    public AccountController(
            RegistrationService registrationService,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            GuestProperties guestProperties
    ) {
        this.registrationService = registrationService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.guestProperties = guestProperties;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerClient(@RequestBody RegistrationRequestDto request) {
        try {
            AccountDto account = request.getAccount();
            ClientDto client = request.getClient();
            if (account == null || client == null) {
                return ResponseEntity.badRequest().body("Both account and client are required.");
            }

            this.registrationService.registerClient(account, client);
            return ResponseEntity.status(HttpStatus.CREATED).body("Client registered successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginClient(@RequestBody AccountDto accountDto) {
        String guestEmail = guestProperties.getEmail();
        if(accountDto.getEmail().equals(guestEmail)){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid email or password."));
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            accountDto.getEmail(),
                            accountDto.getPassword()));

            if (authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserDetails userDetails) {
                String token = jwtService.generateToken(userDetails);
                return ResponseEntity.ok(Map.of("token", token));
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Login failed."));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));
        }
    }
}
