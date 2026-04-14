package com.cs480.spring2026.group18.movie_ticketing_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RegistrationRequestDto {
    private AccountDto account;
    private ClientDto client;
}

