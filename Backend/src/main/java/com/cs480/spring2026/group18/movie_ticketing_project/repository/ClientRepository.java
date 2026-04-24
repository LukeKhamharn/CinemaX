package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ClientDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.EmailDescriptionDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RewardStatusDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

@Repository
public class ClientRepository {
    private final JdbcTemplate jdbcTemplate;

    public ClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addClient(ClientDto  clientDto) {
        String query = "insert into client (email, name, address, description, in_reward_program) values (?, ?, ?, ?, ?)";
        jdbcTemplate.update(query, clientDto.getEmail(), clientDto.getName(), clientDto.getAddress(), clientDto.getDescription(), clientDto.isIn_reward_program());
    }

    public ClientDto getClient(String email) {
        String query = "select * from client where email = ?";
        return jdbcTemplate.queryForObject(query, (rs, rowNum) -> new ClientDto(
                rs.getString("email"),
                rs.getString("name"),
                rs.getString("address"),
                rs.getString("description"),
                rs.getBoolean("in_reward_program")
        ), email);
    }

    public boolean existsByEmail(String email) {
        String query = "select COUNT(*) from client where email = ?";
        Integer count = jdbcTemplate.queryForObject(query, Integer.class, email);
        return count != null && count > 0;
    }

    public void updateDescription(EmailDescriptionDto emailDescriptionDto) {
        String query = "update client set description = ? where email = ?";
        jdbcTemplate.update(query, emailDescriptionDto.getDescription(), emailDescriptionDto.getEmail());
    }

    public RewardStatusDto getRewardStatus(String email) {
        String query = """
                SELECT c.in_reward_program, c.free_tickets,
                       COALESCE(SUM(ts.purchase_quantity), 0) AS tickets_purchased
                FROM client c
                LEFT JOIN ticket_sale ts ON ts.email = c.email
                WHERE c.email = ?
                GROUP BY c.in_reward_program, c.free_tickets
                """;
        return jdbcTemplate.queryForObject(query, (rs, rowNum) ->
                new RewardStatusDto(
                        rs.getBoolean("in_reward_program"),
                        rs.getInt("free_tickets"),
                        rs.getInt("tickets_purchased")
                ), email);
    }

    public int getFreeTickets(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT free_tickets FROM client WHERE email = ?", Integer.class, email);
        if (count == null) {
            return 0;
        }
        return count;
    }

    public void decrementFreeTickets(String email) {
        jdbcTemplate.update("UPDATE client SET free_tickets = free_tickets - 1 WHERE email = ? AND free_tickets > 0", email);
    }

    public void addFreeTickets(String email, int amount) {
        jdbcTemplate.update("UPDATE client SET free_tickets = free_tickets + ? WHERE email = ?", amount, email);
    }

    public int getTotalTicketsPurchased(String email) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(purchase_quantity), 0) FROM ticket_sale WHERE email = ?",
                Integer.class, email);
        if (total == null) {
            return 0;
        }
        return total;
    }
}
