package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminRepository {
    private final JdbcTemplate jdbcTemplate;

    public AdminRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByEmail(String email) {
        String query = "SELECT COUNT(*) FROM admin WHERE email = ?";
        Integer count = this.jdbcTemplate.queryForObject(query, Integer.class, email);
        return count != null && count > 0;
    }
}

