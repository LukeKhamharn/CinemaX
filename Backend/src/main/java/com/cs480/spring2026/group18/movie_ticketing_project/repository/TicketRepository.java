package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.PurchasedTicketDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Repository
public class TicketRepository {
    private final JdbcTemplate jdbcTemplate;
    private final ClientRepository clientRepository;

    public TicketRepository(JdbcTemplate jdbcTemplate, ClientRepository clientRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.clientRepository = clientRepository;
    }

    public Integer getTicketIdByScreening(Integer screeningId) {
        String query = "select ticket_id from ticket where screening_id = ? order by price desc limit 1";
        return jdbcTemplate.queryForObject(query, Integer.class, screeningId);
    }

    public void addTicket(Integer screening_id){
        String query = """
            insert into ticket (screening_id, num_tickets, price)
            select screening_id,
                   theater.occupancy,
                   round(
                       case
                           -- If over 2 years old: 40% discount (multiply by 0.6)
                           when movie.release_date < (CURRENT_DATE - INTERVAL '24 months') then
                               (15
                                + (case when theater.is_3d then 5 else 0 end)
                                + (case when theater.has_fancy_sound then 3 else 0 end)
                                + (case when movie.major_studio then 3 else 0 end)
                               ) * 0.6
                           -- If over 2 months old: 20% discount (multiply by 0.8)
                           when movie.release_date < (CURRENT_DATE - INTERVAL '2 months') then
                               (15
                                + (case when theater.is_3d then 5 else 0 end)
                                + (case when theater.has_fancy_sound then 3 else 0 end)
                                + (case when movie.major_studio then 3 else 0 end)
                               ) * 0.8
                           -- Otherwise: full price (no discount)
                           else
                               15
                               + (case when theater.is_3d then 5 else 0 end)
                               + (case when theater.has_fancy_sound then 3 else 0 end)
                               + (case when movie.major_studio then 3 else 0 end)
                       end, 2
                   ) as price
            from screening
            join theater on screening.theater_id = theater.theater_id
            join movie on screening.movie_id = movie.movie_id
            where screening_id = ?;
        """;
        jdbcTemplate.update(query, screening_id);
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

    public int getNumTicketsInStock(Integer ticket_id, Integer screeningId){
        String query = """
                select num_tickets from ticket where ticket_id = ? and screening_id = ?;
                """;
        Integer result = jdbcTemplate.queryForObject(query, Integer.class, ticket_id, screeningId);
        if(result == null){
            return 0;
        }
        return result;
    }

    public boolean areTicketsInStock(Integer ticketId, Integer screeningId, int numTickets) {
        String query = """
                SELECT CASE
                    WHEN (
                        t.occupancy - COALESCE((
                            SELECT SUM(ts.purchase_quantity)
                            FROM ticket_sale ts
                            WHERE ts.ticket_id = ?
                        ), 0)
                    ) >= ? THEN true
                    ELSE false
                END
                FROM ticket tk
                JOIN screening s ON s.screening_id = tk.screening_id
                JOIN theater t ON t.theater_id = s.theater_id
                WHERE tk.ticket_id = ?
                """;
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(query, Boolean.class, ticketId, numTickets, ticketId));
    }

    public int decrementNumberOfTickets(Integer ticketId, Integer screeningId, int numTickets) {
        String query = """
                UPDATE ticket
                SET num_tickets = num_tickets - ?
                WHERE ticket_id = ?
                AND screening_id = ?
                """;
        return jdbcTemplate.update(query, numTickets, ticketId, screeningId);
    }

    public void bookTicketsGuest(int screeningId, int numTickets) {
        // TODO: allow guests to book tickets
    }
}
