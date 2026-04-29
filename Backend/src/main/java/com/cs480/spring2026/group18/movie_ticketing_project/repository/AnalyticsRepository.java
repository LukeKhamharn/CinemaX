package com.cs480.spring2026.group18.movie_ticketing_project.repository;

import com.cs480.spring2026.group18.movie_ticketing_project.dto.OccupancyRowDto;
import com.cs480.spring2026.group18.movie_ticketing_project.dto.RevenueRowDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public class AnalyticsRepository {
    private final JdbcTemplate jdbcTemplate;

    public AnalyticsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<RevenueRowDto> revenueByMovie() {
        String sql = """
                SELECT m.title AS label,
                       COALESCE(SUM(ts.purchase_quantity), 0) AS tickets_sold,
                       COALESCE(SUM(ts.purchase_quantity * tk.price), 0) AS revenue
                FROM movie m
                JOIN screening s ON m.movie_id = s.movie_id
                JOIN ticket tk ON s.screening_id = tk.screening_id
                LEFT JOIN ticket_sale ts ON ts.ticket_id = tk.ticket_id
                GROUP BY m.title
                ORDER BY revenue DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new RevenueRowDto(
                rs.getString("label"),
                rs.getInt("tickets_sold"),
                rs.getDouble("revenue")));
    }

    public List<RevenueRowDto> revenueByTheater() {
        String sql = """
                SELECT CONCAT('Theater ', t.theater_id) AS label,
                       COALESCE(SUM(ts.purchase_quantity), 0) AS tickets_sold,
                       COALESCE(SUM(ts.purchase_quantity * tk.price), 0) AS revenue
                FROM theater t
                LEFT JOIN screening s ON s.theater_id = t.theater_id
                LEFT JOIN ticket tk ON tk.screening_id = s.screening_id
                LEFT JOIN ticket_sale ts ON ts.ticket_id = tk.ticket_id
                GROUP BY t.theater_id
                ORDER BY t.theater_id
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new RevenueRowDto(
                rs.getString("label"),
                rs.getInt("tickets_sold"),
                rs.getDouble("revenue")));
    }

    public List<RevenueRowDto> revenueByDate() {
        String sql = """
                SELECT s.date::text AS label,
                       COALESCE(SUM(ts.purchase_quantity), 0) AS tickets_sold,
                       COALESCE(SUM(ts.purchase_quantity * tk.price), 0) AS revenue
                FROM screening s
                LEFT JOIN ticket tk ON tk.screening_id = s.screening_id
                LEFT JOIN ticket_sale ts ON ts.ticket_id = tk.ticket_id
                GROUP BY s.date
                ORDER BY s.date
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new RevenueRowDto(
                rs.getString("label"),
                rs.getInt("tickets_sold"),
                rs.getDouble("revenue")));
    }

    public OccupancyRowDto screeningAnalytics(int screeningId) {
        String sql = """
                SELECT s.screening_id,
                       m.title AS movie_title,
                       s.date,
                       s.time,
                       s.theater_id,
                       t.occupancy AS capacity,
                       COALESCE(SUM(ts.purchase_quantity), 0) AS tickets_sold,
                       ROUND(100.0 * COALESCE(SUM(ts.purchase_quantity), 0) / t.occupancy, 1) AS occupancy_rate
                FROM screening s
                JOIN movie m ON m.movie_id = s.movie_id
                JOIN theater t ON t.theater_id = s.theater_id
                LEFT JOIN ticket tk ON tk.screening_id = s.screening_id
                LEFT JOIN ticket_sale ts ON ts.ticket_id = tk.ticket_id
                WHERE s.screening_id = ?
                GROUP BY s.screening_id, m.title, s.date, s.time, s.theater_id, t.occupancy
                """;
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new OccupancyRowDto(
                rs.getInt("screening_id"),
                rs.getString("movie_title"),
                rs.getObject("date", LocalDate.class),
                rs.getObject("time", LocalTime.class),
                rs.getInt("theater_id"),
                rs.getInt("capacity"),
                rs.getInt("tickets_sold"),
                rs.getDouble("occupancy_rate")), screeningId);
    }

    public List<OccupancyRowDto> occupancyPerScreening() {
        String sql = """
                SELECT s.screening_id,
                       m.title AS movie_title,
                       s.date,
                       s.time,
                       s.theater_id,
                       t.occupancy AS capacity,
                       COALESCE(SUM(ts.purchase_quantity), 0) AS tickets_sold,
                       ROUND(100.0 * COALESCE(SUM(ts.purchase_quantity), 0) / t.occupancy, 1) AS occupancy_rate
                FROM screening s
                JOIN movie m ON m.movie_id = s.movie_id
                JOIN theater t ON t.theater_id = s.theater_id
                LEFT JOIN ticket tk ON tk.screening_id = s.screening_id
                LEFT JOIN ticket_sale ts ON ts.ticket_id = tk.ticket_id
                GROUP BY s.screening_id, m.title, s.date, s.time, s.theater_id, t.occupancy
                ORDER BY s.date DESC, s.time DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new OccupancyRowDto(
                rs.getInt("screening_id"),
                rs.getString("movie_title"),
                rs.getObject("date", LocalDate.class),
                rs.getObject("time", LocalTime.class),
                rs.getInt("theater_id"),
                rs.getInt("capacity"),
                rs.getInt("tickets_sold"),
                rs.getDouble("occupancy_rate")));
    }
}
