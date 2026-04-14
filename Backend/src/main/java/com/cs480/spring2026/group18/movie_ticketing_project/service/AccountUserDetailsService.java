package com.cs480.spring2026.group18.movie_ticketing_project.service;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.AccountDto;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.AdminRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.AccountRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.repository.ClientRepository;
import com.cs480.spring2026.group18.movie_ticketing_project.security.AccountUserDetails;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountUserDetailsService implements UserDetailsService {
    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final AdminRepository adminRepository;

    public AccountUserDetailsService(
            AccountRepository accountRepository,
            ClientRepository clientRepository,
            AdminRepository adminRepository) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    @NonNull
    public UserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        AccountDto account = accountRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Account not found for email: " + email));

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (clientRepository.existsByEmail(email)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_CLIENT"));
        }
        if (adminRepository.existsByEmail(email)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }
        if (authorities.isEmpty()) {
            throw new UsernameNotFoundException("No role assigned for email: " + email);
        }

        return new AccountUserDetails(account.getEmail(), account.getPassword(), authorities);
    }
}




