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

    @Transactional
    public void bookTickets(int screeningId, int numTickets, String clientEmail, String cardNumber, boolean useRewardTicket) {
        // Lock the screening row to prevent concurrent overbooking
        jdbcTemplate.queryForObject(
                "SELECT screening_id FROM screening WHERE screening_id = ? FOR UPDATE",
                Integer.class, screeningId);

        // Check available seats inside the lock
        String availableQuery = """
                SELECT t.occupancy - COALESCE(
                        (select sum(ts.purchase_quantity)
                         from ticket_sale as ts
                                  join ticket as tk on ts.ticket_id = tk.ticket_id
                         where tk.screening_id = ?)
                , 0)
                FROM theater t
                JOIN screening s ON s.theater_id = t.theater_id
                WHERE s.screening_id = ?
                """;
        Integer available = jdbcTemplate.queryForObject(availableQuery, Integer.class, screeningId, screeningId);

        int seatsAvailable = 0;
        if (available != null) {
            seatsAvailable = available;
        }
        if (seatsAvailable < numTickets) {
            throw new IllegalStateException("Not enough seats available. Only " + seatsAvailable + " left.");
        }

        // Validate and apply reward ticket
        if (useRewardTicket) {
            int freeTickets = clientRepository.getFreeTickets(clientEmail);
            if (freeTickets <= 0) {
                throw new IllegalStateException("No free reward tickets available.");
            }
            clientRepository.decrementFreeTickets(clientEmail);
        }

        // Calculate price
        String priceQuery = """
                SELECT m.release_date, m.major_studio, t.is_3d, t.has_fancy_sound
                FROM screening s
                JOIN movie m ON m.movie_id = s.movie_id
                JOIN theater t ON t.theater_id = s.theater_id
                WHERE s.screening_id = ?
                """;
        double[] priceHolder = new double[1];
        jdbcTemplate.query(priceQuery, rs -> {
            LocalDate releaseDate = rs.getObject("release_date", LocalDate.class);
            boolean majorStudio = rs.getBoolean("major_studio");
            boolean is3d = rs.getBoolean("is_3d");
            boolean hasFancySound = rs.getBoolean("has_fancy_sound");
            priceHolder[0] = calculatePrice(releaseDate, majorStudio, is3d, hasFancySound);
        }, screeningId);

        // If using reward ticket, insert a $0 ticket for the free one, and paid tickets for the rest
        if (useRewardTicket && numTickets > 1) {
            Integer freeTicketId = jdbcTemplate.queryForObject(
                    "INSERT INTO ticket (screening_id, num_tickets, price) VALUES (?, ?, ?) RETURNING ticket_id",
                    Integer.class, screeningId, 1, 0.0);
            jdbcTemplate.update(
                    "INSERT INTO ticket_sale (ticket_id, email, card_number, purchase_quantity) VALUES (?, ?, ?, ?)",
                    freeTicketId, clientEmail, cardNumber, 1);

            Integer paidTicketId = jdbcTemplate.queryForObject(
                    "INSERT INTO ticket (screening_id, num_tickets, price) VALUES (?, ?, ?) RETURNING ticket_id",
                    Integer.class, screeningId, numTickets - 1, priceHolder[0]);
            jdbcTemplate.update(
                    "INSERT INTO ticket_sale (ticket_id, email, card_number, purchase_quantity) VALUES (?, ?, ?, ?)",
                    paidTicketId, clientEmail, cardNumber, numTickets - 1);
        } else if (useRewardTicket) {
            // numTickets == 1, entirely free
            Integer ticketId = jdbcTemplate.queryForObject(
                    "INSERT INTO ticket (screening_id, num_tickets, price) VALUES (?, ?, ?) RETURNING ticket_id",
                    Integer.class, screeningId, 1, 0.0);
            jdbcTemplate.update(
                    "INSERT INTO ticket_sale (ticket_id, email, card_number, purchase_quantity) VALUES (?, ?, ?, ?)",
                    ticketId, clientEmail, cardNumber, 1);
        } else {
            Integer ticketId = jdbcTemplate.queryForObject(
                    "INSERT INTO ticket (screening_id, num_tickets, price) VALUES (?, ?, ?) RETURNING ticket_id",
                    Integer.class, screeningId, numTickets, priceHolder[0]);
            jdbcTemplate.update(
                    "INSERT INTO ticket_sale (ticket_id, email, card_number, purchase_quantity) VALUES (?, ?, ?, ?)",
                    ticketId, clientEmail, cardNumber, numTickets);
        }

        // Award free tickets to reward program members every 10 tickets purchased
        int totalAfter = clientRepository.getTotalTicketsPurchased(clientEmail);
        int totalBefore = totalAfter - numTickets;
        if (totalBefore < 0) {
            totalBefore = 0;
        }
        int newFreeTicketsEarned = (totalAfter / 10) - (totalBefore / 10);
        if (newFreeTicketsEarned > 0) {
            clientRepository.addFreeTickets(clientEmail, newFreeTicketsEarned);
        }
    }

    @Transactional
    public void bookTicketsGuest(int screeningId, int numTickets) {
        // Lock the screening row to prevent concurrent overbooking
        jdbcTemplate.queryForObject(
                "SELECT screening_id FROM screening WHERE screening_id = ? FOR UPDATE",
                Integer.class, screeningId);

        // Check available seats inside the lock
        String availableQuery = """
                SELECT t.occupancy - COALESCE(
                        (select sum(ts.purchase_quantity)
                         from ticket_sale as ts
                                  join ticket as tk on ts.ticket_id = tk.ticket_id
                         where tk.screening_id = ?)
                , 0)
                FROM theater t
                JOIN screening s ON s.theater_id = t.theater_id
                WHERE s.screening_id = ?
                """;
        Integer available = jdbcTemplate.queryForObject(availableQuery, Integer.class, screeningId, screeningId);

        int seatsAvailable = 0;
        if (available != null) {
            seatsAvailable = available;
        }
        if (seatsAvailable < numTickets) {
            throw new IllegalStateException("Not enough seats available. Only " + seatsAvailable + " left.");
        }

        // Calculate price (same rules as normal booking)
        String priceQuery = """
                SELECT m.release_date, m.major_studio, t.is_3d, t.has_fancy_sound
                FROM screening s
                JOIN movie m ON m.movie_id = s.movie_id
                JOIN theater t ON t.theater_id = s.theater_id
                WHERE s.screening_id = ?
                """;
        double[] priceHolder = new double[1];
        jdbcTemplate.query(priceQuery, rs -> {
            LocalDate releaseDate = rs.getObject("release_date", LocalDate.class);
            boolean majorStudio = rs.getBoolean("major_studio");
            boolean is3d = rs.getBoolean("is_3d");
            boolean hasFancySound = rs.getBoolean("has_fancy_sound");
            priceHolder[0] = calculatePrice(releaseDate, majorStudio, is3d, hasFancySound);
        }, screeningId);

        Integer ticketId = jdbcTemplate.queryForObject(
                "INSERT INTO ticket (screening_id, num_tickets, price) VALUES (?, ?, ?) RETURNING ticket_id",
                Integer.class, screeningId, numTickets, priceHolder[0]);
        jdbcTemplate.update(
                "INSERT INTO ticket_sale (ticket_id, email, card_number, purchase_quantity) VALUES (?, ?, ?, ?)",
                ticketId, null, null, numTickets);
    }

    public static double calculatePrice(LocalDate releaseDate, boolean majorStudio, boolean is3d, boolean hasFancySound) {
        double price = 15.0;
        if (is3d) price += 5.0;
        if (hasFancySound) price += 3.0;
        if (majorStudio) price += 3.0;

        long monthsOld = ChronoUnit.MONTHS.between(releaseDate, LocalDate.now());
        if (monthsOld > 24) {
            price *= 0.6;
        } else if (monthsOld > 2) {
            price *= 0.8;
        }

        return Math.round(price * 100.0) / 100.0;
    }
}
