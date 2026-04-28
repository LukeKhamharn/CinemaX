package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class TicketSaleRepository {
    private final JdbcTemplate jdbcTemplate;

    public TicketSaleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void bookTickets(Integer screeningId, Integer ticket_id, String email, String cardNumber, int purchaseQuantity) {
        String query = """
                INSERT INTO ticket_sale (screening_id, ticket_id, email, card_number, purchase_quantity) VALUES
                (?, ?, ?, ?, ?);
                """;
        jdbcTemplate.update(query, screeningId, ticket_id, email, cardNumber, purchaseQuantity);
    }

    public List<PurchasedTicketDto> getPurchasedTickets(String clientEmail) {
        String query = """
                SELECT ts.sale_id,
                       s.screening_id,
                       m.title AS movie_title,
                       s.date,
                       s.time,
                       s.theater_id,
                       ts.purchase_quantity,
                       tk.price AS price_per_ticket,
                       tk.price * ts.purchase_quantity AS total_price
                FROM ticket_sale ts
                JOIN ticket tk ON tk.ticket_id = ts.ticket_id
                JOIN screening s ON s.screening_id = tk.screening_id
                JOIN movie m ON m.movie_id = s.movie_id
                WHERE ts.email = ?
                ORDER BY s.date DESC, s.time DESC, ts.sale_id DESC
                """;

        return jdbcTemplate.query(query, (rs, rowNum) -> new PurchasedTicketDto(
                rs.getInt("sale_id"),
                rs.getInt("screening_id"),
                rs.getString("movie_title"),
                rs.getObject("date", LocalDate.class),
                rs.getObject("time", java.time.LocalTime.class),
                rs.getInt("theater_id"),
                rs.getInt("purchase_quantity"),
                rs.getBigDecimal("price_per_ticket"),
                rs.getBigDecimal("total_price")
        ), clientEmail);
    }
}
