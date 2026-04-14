package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.AccountDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.AccountRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.ClientRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {
    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            AccountRepository accountRepository,
            ClientRepository clientRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Handles client registration.
     * Note: Contains @Transactional to ensure all database operations either succeed or fail all together.
     * @param accountDto the account to register
     */
    @Transactional
    public void registerClient(AccountDto accountDto, ClientDto clientDto) {
        if (clientDto == null) {
            throw new IllegalArgumentException("Client details are required.");
        }

        String email = accountDto.getEmail();
        String password = accountDto.getPassword();
        String name = clientDto.getName();
        String address = clientDto.getAddress();
        String description = clientDto.getDescription();
        boolean inRewardProgram = clientDto.isIn_reward_program();

        if (accountRepository.checkAccountExists(email)) {
            throw new IllegalArgumentException("Account with email " + email + " already exists.");
        }

        String hashedPassword = passwordEncoder.encode(password);
        AccountDto newAccountDto = new AccountDto(email, hashedPassword);
        ClientDto newClientDto = new ClientDto(email, name, address, description, inRewardProgram);

        accountRepository.addAccount(newAccountDto);
        clientRepository.addClient(newClientDto);
    }
}
