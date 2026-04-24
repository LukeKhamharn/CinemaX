package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.ActorDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.MovieSearchResultDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.ScreeningOptionDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.cs480.spring2026.group18.movie_ticketing_project.repository.ClientRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class TicketRepository {
    private final JdbcTemplate jdbcTemplate;
    private final ClientRepository clientRepository;

    public TicketRepository(JdbcTemplate jdbcTemplate, ClientRepository clientRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.clientRepository = clientRepository;
    }

    public List<MovieSearchResultDto> searchScreenings(String title, LocalDate date, LocalTime timeAfter) {
        StringBuilder sql = new StringBuilder("""
            SELECT
                m.movie_id, m.title, m.major_studio, m.release_date, m.length_minutes,
                s.screening_id, s.theater_id, s.date, s.time,
                t.is_3d, t.has_fancy_sound, t.occupancy,
                COALESCE(SUM(tk.num_tickets), 0) AS tickets_sold
            FROM movie m
            JOIN screening s ON s.movie_id = m.movie_id
            JOIN theater t ON t.theater_id = s.theater_id
            LEFT JOIN ticket tk ON tk.screening_id = s.screening_id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (title != null && !title.isBlank()) {
            sql.append(" AND LOWER(m.title) LIKE LOWER(?) ");
            params.add("%" + title + "%");
        }
        if (date != null) {
            sql.append(" AND s.date = ? ");
            params.add(date);
        }
        if (timeAfter != null) {
            sql.append(" AND s.time >= ? ");
            params.add(timeAfter);
        }

        sql.append("""
            GROUP BY m.movie_id, m.title, m.major_studio, m.release_date, m.length_minutes,
                     s.screening_id, s.theater_id, s.date, s.time, t.is_3d, t.has_fancy_sound, t.occupancy
            HAVING t.occupancy - COALESCE(SUM(tk.num_tickets), 0) > 0
            ORDER BY s.date, s.time
            """);

        Map<Integer, MovieSearchResultDto> movieMap = new LinkedHashMap<>();

        jdbcTemplate.query(sql.toString(), (rs, rowNum) -> {
            int movieId = rs.getInt("movie_id");
            LocalDate releaseDate = rs.getObject("release_date", LocalDate.class);
            boolean majorStudio = rs.getBoolean("major_studio");
            boolean is3d = rs.getBoolean("is_3d");
            boolean hasFancySound = rs.getBoolean("has_fancy_sound");
            int occupancy = rs.getInt("occupancy");
            int ticketsSold = rs.getInt("tickets_sold");
            int availableSeats = occupancy - ticketsSold;
            double price = calculatePrice(releaseDate, majorStudio, is3d, hasFancySound);

            ScreeningOptionDto screening = new ScreeningOptionDto(
                    rs.getInt("screening_id"),
                    rs.getInt("theater_id"),
                    rs.getObject("date", LocalDate.class),
                    rs.getObject("time", LocalTime.class),
                    is3d,
                    hasFancySound,
                    availableSeats,
                    price
            );

            if (!movieMap.containsKey(movieId)) {
                MovieSearchResultDto movie = new MovieSearchResultDto(
                        movieId,
                        rs.getString("title"),
                        majorStudio,
                        releaseDate,
                        rs.getInt("length_minutes"),
                        new ArrayList<>()
                );
                movieMap.put(movieId, movie);
            }
            movieMap.get(movieId).getScreenings().add(screening);
            return null;
        }, params.toArray());

        List<MovieSearchResultDto> movies = new ArrayList<>(movieMap.values());

        for (MovieSearchResultDto movie : movies) {
            int id = movie.getMovieId();

            String originalLang = jdbcTemplate.queryForObject(
                    "SELECT l.name FROM language l JOIN movie m ON m.original_language_id = l.language_id WHERE m.movie_id = ?",
                    String.class, id);
            movie.setOriginalLanguage(originalLang);

            List<String> availableLangs = jdbcTemplate.queryForList(
                    "SELECT l.name FROM language l JOIN movie_language ml ON ml.language_id = l.language_id WHERE ml.movie_id = ?",
                    String.class, id);
            movie.setAvailableLanguages(availableLangs);

            List<String> directors = jdbcTemplate.queryForList(
                    "SELECT p.name FROM persons p JOIN movie_director md ON md.person_id = p.person_id WHERE md.movie_id = ?",
                    String.class, id);
            movie.setDirectors(directors);

            List<String> writers = jdbcTemplate.queryForList(
                    "SELECT p.name FROM persons p JOIN movie_writer mw ON mw.person_id = p.person_id WHERE mw.movie_id = ?",
                    String.class, id);
            movie.setWriters(writers);

            List<String> producers = jdbcTemplate.queryForList(
                    "SELECT p.name FROM persons p JOIN movie_producer mp ON mp.person_id = p.person_id WHERE mp.movie_id = ?",
                    String.class, id);
            movie.setProducers(producers);

            List<ActorDto> actors = jdbcTemplate.query(
                    "SELECT p.name, ma.character_name FROM persons p JOIN movie_actor ma ON ma.person_id = p.person_id WHERE ma.movie_id = ?",
                    (rs, rowNum) -> new ActorDto(rs.getString("name"), rs.getString("character_name")),
                    id);
            movie.setActors(actors);
        }

        return movies;
    }

    @Transactional
    public void bookTickets(int screeningId, int numTickets, String clientEmail, String cardNumber, boolean useRewardTicket) {
        // Lock the screening row to prevent concurrent overbooking
        jdbcTemplate.queryForObject(
                "SELECT screening_id FROM screening WHERE screening_id = ? FOR UPDATE",
                Integer.class, screeningId);

        // Check available seats inside the lock
        String availableQuery = """
                SELECT t.occupancy - COALESCE(SUM(tk.num_tickets), 0)
                FROM theater t
                JOIN screening s ON s.theater_id = t.theater_id
                LEFT JOIN ticket tk ON tk.screening_id = s.screening_id
                WHERE s.screening_id = ?
                GROUP BY t.occupancy
                """;
        Integer available = jdbcTemplate.queryForObject(availableQuery, Integer.class, screeningId);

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
