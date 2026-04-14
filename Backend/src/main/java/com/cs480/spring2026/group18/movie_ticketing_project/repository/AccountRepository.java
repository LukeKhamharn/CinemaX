package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.AccountDto;
import java.util.Optional;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {
    private final JdbcTemplate jdbcTemplate;

    public  AccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Checks if account exists in the database
     * @param email the account's email to check
     * @return true if it exists, false otherwise
     */
    public boolean checkAccountExists(String email){
        String query = "select COUNT(*) from account where email = ?";
        // Integer class allows null values, int does not.
        Integer count = this.jdbcTemplate.queryForObject(query, Integer.class, email);
        return  count !=  null && count > 0;
    }

    public void addAccount(AccountDto accountDto) {
        String query = "INSERT INTO account (email, password) VALUES (?, ?)";
        this.jdbcTemplate.update(query, accountDto.getEmail(), accountDto.getPassword());
    }

    public Optional<AccountDto> findByEmail(String email) {
        String query = "SELECT email, password FROM account WHERE email = ?";
        try {
            AccountDto account = this.jdbcTemplate.queryForObject(
                    query,
                    (rs, rowNum) -> new AccountDto(rs.getString("email"), rs.getString("password")),
                    email);
            return Optional.ofNullable(account);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}

