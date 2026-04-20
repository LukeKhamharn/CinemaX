package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ClientRepository {
    private final JdbcTemplate jdbcTemplate;

    public ClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addClient(ClientDto  clientDto) {
        String query = "insert into client (email, name, address, description, in_reward_program) values (?, ?, ?, ?, ?)";
        this.jdbcTemplate.update(query, clientDto.getEmail(), clientDto.getName(), clientDto.getAddress(), clientDto.getDescription(), clientDto.isIn_reward_program());
    }

    public boolean existsByEmail(String email) {
        String query = "select COUNT(*) from client where email = ?";
        Integer count = this.jdbcTemplate.queryForObject(query, Integer.class, email);
        return count != null && count > 0;
    }
}
